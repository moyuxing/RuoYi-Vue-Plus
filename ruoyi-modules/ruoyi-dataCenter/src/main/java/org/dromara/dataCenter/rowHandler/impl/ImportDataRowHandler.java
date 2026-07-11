package org.dromara.dataCenter.rowHandler.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.dromara.base.service.IBaseStoreService;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;
import org.dromara.dataCenter.domain.enums.FieldAttributeEnum;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.rowHandler.MyRowHandler;
import org.dromara.dataCenter.utils.FieldInfoUtil;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.BiConsumer;

/**
 * 数据导入行处理器
 * 负责将Excel/CSV行数据转换为动态表的INSERT操作
 * 支持批量累积、店铺名自动转换、去重策略分发
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
public class ImportDataRowHandler implements MyRowHandler {

    protected int sheetIndex;
    protected int titleRowStart;
    protected int dataRowStart;
    protected int batchSize = 500;

    protected TableInfoVo tableInfoVo;
    protected TableDataBo tableDataBo;
    protected LinkedHashMap<String, Integer> titleMap = new LinkedHashMap<>();
    protected List<Map<String, Object>> batchDataList = new ArrayList<>();

    /** 总处理行数 */
    protected int totalCount = 0;
    /** 错误行数据 */
    protected List<LinkedHashMap<String, Object>> errorList = new ArrayList<>();
    /** 错误信息 */
    protected StringBuilder errorMsgBuilder = new StringBuilder();
    /** 批次号 */
    protected Long batchNumber;
    /** 批量写回调 */
    protected BiConsumer<List<Map<String, Object>>, MyRowHandler> batchHandler;
    /** 店铺基础资料服务 */
    protected IBaseStoreService baseStoreService;

    public ImportDataRowHandler(TableInfoVo tableInfoVo, TableDataBo tableDataBo,
                                BiConsumer<List<Map<String, Object>>, MyRowHandler> batchHandler) {
        this(tableInfoVo, tableDataBo, batchHandler, null);
    }

    public ImportDataRowHandler(TableInfoVo tableInfoVo, TableDataBo tableDataBo,
                                BiConsumer<List<Map<String, Object>>, MyRowHandler> batchHandler,
                                IBaseStoreService baseStoreService) {
        this.tableInfoVo = tableInfoVo;
        this.tableDataBo = tableDataBo;
        this.batchHandler = batchHandler;
        this.baseStoreService = baseStoreService;
        this.sheetIndex = tableInfoVo.getSheetIndex() != null ? tableInfoVo.getSheetIndex() : 0;
        this.titleRowStart = tableDataBo.getTitleRowStart() != null ? tableDataBo.getTitleRowStart()
            : (tableInfoVo.getTitleRowStart() != null ? tableInfoVo.getTitleRowStart() : 1);
        this.dataRowStart = tableDataBo.getDataRowStart() != null ? tableDataBo.getDataRowStart()
            : (tableInfoVo.getDataRowStart() != null ? tableInfoVo.getDataRowStart() : 2);
        this.batchNumber = RandomUtil.randomLong(1000000000L, 9999999999L);
    }

    public void setBaseStoreService(IBaseStoreService baseStoreService) {
        this.baseStoreService = baseStoreService;
    }

    @Override
    public void beforeRead() {
        // 导入前预处理：TIMERANGE策略先删除旧数据
        if (tableInfoVo.getDedupStrategy() == DedupStrategyEnum.TIME_RANGE) {
            // 由TableDataService在importFile中处理
        }
    }

    @Override
    public void handle(int sheetIndex, long rowIndex, List<Object> row) {
        if (sheetIndex != this.sheetIndex) {
            return;
        }
        int rowNum = (int) rowIndex + 1;
        if (rowNum == titleRowStart) {
            buildTitleMapFromExcel(row);
        } else if (rowNum >= dataRowStart) {
            processRow(row);
        }
    }

    @Override
    public void handle(CsvRow csvRow) {
        processRow(csvRow);
    }

    private void processRow(List<?> row) {
        Map<String, Object> dataMap = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : titleMap.entrySet()) {
            String fieldName = resolveFieldName(entry.getKey(), entry.getValue());
            int columnIndex = entry.getValue();
            if (columnIndex >= 0 && columnIndex < row.size()) {
                dataMap.put(fieldName, row.get(columnIndex));
            }
        }
        batchDataList.add(dataMap);
        totalCount++;

        if (batchDataList.size() >= batchSize) {
            flushBatch();
        }
    }

    /**
     * 批量写入核心逻辑（子类可重写以添加预处理/后处理）
     */
    protected void doImport() {
        convertSiteNames();
        convertPeriod();
        buildSystemFields();
        batchHandler.accept(new ArrayList<>(batchDataList), this);
    }

    private void flushBatch() {
        if (batchDataList.isEmpty()) {
            return;
        }
        try {
            doImport();
        } catch (Exception e) {
            log.error("批量写入失败，行数: {}", batchDataList.size(), e);
            batchDataList.forEach(row -> errorList.add(new LinkedHashMap<>(row)));
            if (errorMsgBuilder.length() > 0) {
                errorMsgBuilder.append("; ");
            }
            errorMsgBuilder.append(e.getMessage());
        }
        batchDataList.clear();
    }

    /**
     * 将标记为SITENAME的字段自动转换为siteId
     */
    private void convertSiteNames() {
        if (tableDataBo.getSiteId() != null) {
            return;
        }

        List<FieldInfoVo> fieldInfoList = tableInfoVo.getFieldInfoList();
        if (fieldInfoList == null || fieldInfoList.isEmpty()) {
            return;
        }

        // 找到所有标记为SITE_NAME的字段
        List<FieldInfoVo> siteNameFields = fieldInfoList.stream()
            .filter(f -> f.getFieldAttribute() == FieldAttributeEnum.SITE_NAME)
            .toList();

        if (siteNameFields.isEmpty()) {
            return;
        }

        for (Map<String, Object> row : batchDataList) {
            Long siteId = null;
            for (FieldInfoVo field : siteNameFields) {
                Object siteNameValue = getRowValue(row, field);
                if (siteNameValue == null || StrUtil.isBlank(siteNameValue.toString())) {
                    continue;
                }
                if (baseStoreService == null) {
                    throw new RuntimeException("店铺基础资料服务不可用，无法识别Excel中的店铺信息");
                }
                siteId = baseStoreService.resolveStoreId(siteNameValue);
                row.put("site_id", siteId);
                break;
            }
            if (siteId == null) {
                throw new RuntimeException("当前表包含店铺字段，请在Excel店铺列填写店铺名称/编码，或导入时选择绑定店铺");
            }
        }
    }

    private String resolveFieldName(String title, int columnIndex) {
        List<FieldInfoVo> fieldInfoList = tableInfoVo.getFieldInfoList();
        if (fieldInfoList == null || fieldInfoList.isEmpty()) {
            return title;
        }
        for (FieldInfoVo field : fieldInfoList) {
            if (StrUtil.equals(title, field.getFieldName()) || StrUtil.equals(title, field.getFieldDisplay())) {
                return field.getFieldName();
            }
        }
        for (FieldInfoVo field : fieldInfoList) {
            if (!Boolean.TRUE.equals(field.getSysIdentifier())
                && field.getCellIndex() != null
                && field.getCellIndex() == columnIndex) {
                return field.getFieldName();
            }
        }
        return title;
    }

    private Object getRowValue(Map<String, Object> row, FieldInfoVo field) {
        if (row.containsKey(field.getFieldName())) {
            return row.get(field.getFieldName());
        }
        if (row.containsKey(field.getFieldDisplay())) {
            return row.get(field.getFieldDisplay());
        }
        return null;
    }

    /**
     * 将标记为PERIOD的字段值提取年月到period字段
     */
    private void convertPeriod() {
        List<FieldInfoVo> fieldInfoList = tableInfoVo.getFieldInfoList();
        if (fieldInfoList == null || fieldInfoList.isEmpty()) {
            return;
        }

        // 找到所有标记为PERIOD的字段
        List<FieldInfoVo> periodFields = fieldInfoList.stream()
            .filter(f -> f.getFieldAttribute() == FieldAttributeEnum.PERIOD)
            .toList();

        if (periodFields.isEmpty()) {
            return;
        }

        for (Map<String, Object> row : batchDataList) {
            for (FieldInfoVo field : periodFields) {
                Object value = row.get(field.getFieldName());
                if (value != null) {
                    String periodStr = FieldInfoUtil.extractYearMonth(value.toString());
                    if (periodStr != null) {
                        row.put("period", periodStr);
                        break; // 只取第一个PERIOD字段的值
                    }
                }
            }
        }
    }

    /**
     * 构建系统字段
     */
    private void buildSystemFields() {
        String importTime = DateUtil.format(LocalDateTime.now(), "yyyy-MM-dd HH:mm:ss");
        for (Map<String, Object> row : batchDataList) {
            row.put("batch_no", String.valueOf(batchNumber));
            if (tableDataBo.getSiteId() != null) {
                row.put("site_id", tableDataBo.getSiteId());
            }
            row.put("import_time", importTime);
            // period由convertPeriod()设置，此处不再覆盖
            if (!row.containsKey("period")) {
                row.put("period", DateUtil.format(LocalDateTime.now(), "yyyyMM"));
            }
        }
    }

    @Override
    public void doAfterAllAnalysed() {
        flushBatch();
    }

    @Override
    public void buildTitleMapFromExcel(List<Object> row) {
        for (int i = 0; i < row.size(); i++) {
            String title = row.get(i) != null ? row.get(i).toString().trim() : "";
            if (StrUtil.isEmpty(title)) {
                continue;
            }
            while (titleMap.containsKey(title)) {
                title += "1";
            }
            titleMap.put(title, i);
        }
    }

    @Override
    public void buildTitleMapFromCsv(List<String> row) {
        for (int i = 0; i < row.size(); i++) {
            String title = row.get(i) != null ? row.get(i).trim() : "";
            if (StrUtil.isEmpty(title)) {
                continue;
            }
            while (titleMap.containsKey(title)) {
                title += "1";
            }
            titleMap.put(title, i);
        }
    }

    @Override
    public LinkedHashMap<String, Integer> getTitleMap() {
        return titleMap;
    }

    @Override
    public TableInfoVo getTableInfoVo() {
        return tableInfoVo;
    }

    @Override
    public List<Map<String, Object>> getBatchDataList() {
        return batchDataList;
    }

    @Override
    public Integer getTitleRowStart() {
        return titleRowStart;
    }

    @Override
    public Integer getDataRowStart() {
        return dataRowStart;
    }

    @Override
    public Integer getTotalCount() {
        return totalCount;
    }

    @Override
    public TableDataBo getTableDataBo() {
        return tableDataBo;
    }

    @Override
    public Long getBatchNumber() {
        return batchNumber;
    }

    @Override
    public void afterRead() {
        flushBatch();
    }

    @Override
    public List<LinkedHashMap<String, Object>> getErrorList() {
        return errorList;
    }

    @Override
    public String getErrorMsg() {
        return errorMsgBuilder.length() > 0 ? errorMsgBuilder.toString() : null;
    }
}
