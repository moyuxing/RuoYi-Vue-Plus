package org.dromara.dataCenter.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;
import org.dromara.dataCenter.domain.enums.FieldAttributeEnum;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.domain.vo.ImportResult;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.mapper.TableDataMapper;
import org.dromara.dataCenter.reader.MyReader;
import org.dromara.dataCenter.reader.ReaderFactory;
import org.dromara.dataCenter.rowHandler.MyRowHandler;
import org.dromara.dataCenter.rowHandler.MyRowHandlerFactory;
import org.dromara.dataCenter.service.IFieldInfoService;
import org.dromara.dataCenter.service.ITableDataService;
import org.dromara.dataCenter.service.ITableInfoService;
import org.dromara.dataCenter.utils.FieldInfoUtil;
import org.dromara.dataCenter.utils.SqlHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * 动态表数据Service实现
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class TableDataServiceImpl implements ITableDataService {

    private final TableDataMapper tableDataMapper;
    private final IFieldInfoService fieldInfoService;
    private final ITableInfoService tableInfoService;
    private final JdbcTemplate jdbcTemplate;
    private final MyRowHandlerFactory myRowHandlerFactory;

    @Override
    public PageResult<Map<String, Object>> queryDataPageList(TableDataBo bo, PageQuery pageQuery) {
        TableInfoVo tableInfoVo = tableInfoService.queryById(bo.getTableId());
        List<FieldInfoVo> fieldInfos = fieldInfoService.queryListByTableId(tableInfoVo.getId());

        if (StrUtil.isEmpty(pageQuery.getOrderByColumn())) {
            pageQuery.setOrderByColumn("id");
            pageQuery.setIsAsc("desc");
        }
        Page<Map<String, Object>> page = tableDataMapper.queryDataPageList(bo, tableInfoVo, fieldInfos, pageQuery.build());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    @Transactional
    public void importData(List<Map<String, Object>> dataList, MyRowHandler rowHandler) {
        LinkedHashMap<String, Integer> titleMap = rowHandler.getTitleMap();
        TableInfoVo tableInfoVo = rowHandler.getTableInfoVo();
        List<FieldInfoVo> fieldInfoVos = fieldInfoService.queryListByTableId(tableInfoVo.getId());
        insertBatch(tableInfoVo, fieldInfoVos, titleMap, dataList);
    }

    private void insertBatch(TableInfoVo tableInfoVo, List<FieldInfoVo> fieldInfos, Map<String, Integer> titleMap, List<Map<String, Object>> dataList) {
        if (dataList.isEmpty()) {
            return;
        }

        String tableName = tableInfoVo.getTableName();
        StringBuilder fieldNameSb = new StringBuilder();
        StringBuilder placeholderSb = new StringBuilder();
        List<FieldInfoVo> matchedFields = new ArrayList<>();

        for (FieldInfoVo fieldInfoVo : fieldInfos) {
            // 系统字段id跳过（自增）
            if ("id".equals(fieldInfoVo.getFieldName()) && Boolean.TRUE.equals(fieldInfoVo.getSysIdentifier())) {
                continue;
            }
            // 系统字段create_time/update_time跳过（数据库default值）
            if ("create_time".equals(fieldInfoVo.getFieldName()) || "update_time".equals(fieldInfoVo.getFieldName())) {
                continue;
            }
            if (hasImportColumn(fieldInfoVo, titleMap)
                || "batch_no".equals(fieldInfoVo.getFieldName())
                || "site_id".equals(fieldInfoVo.getFieldName())
                || "import_time".equals(fieldInfoVo.getFieldName())
                || "period".equals(fieldInfoVo.getFieldName())) {
                fieldNameSb.append(SqlHelper.quote(fieldInfoVo.getFieldName())).append(",");
                placeholderSb.append("?,");
                matchedFields.add(fieldInfoVo);
            }
        }

        if (matchedFields.isEmpty()) {
            log.warn("没有匹配的字段可插入");
            return;
        }

        String fieldNames = fieldNameSb.substring(0, fieldNameSb.length() - 1);
        String placeholders = placeholderSb.substring(0, placeholderSb.length() - 1);
        String insertSql = SqlHelper.buildInsert(tableName, fieldNames, placeholders,
            tableInfoVo.getDedupStrategy(), tableInfoVo.getDataProcessType(), matchedFields);

        List<Object[]> batchArgs = new ArrayList<>();
        for (Map<String, Object> row : dataList) {
            Object[] values = new Object[matchedFields.size()];
            for (int i = 0; i < matchedFields.size(); i++) {
                FieldInfoVo fieldInfoVo = matchedFields.get(i);
                Object obj = row.get(fieldInfoVo.getFieldName());
                try {
                    values[i] = FieldInfoUtil.convertVal(fieldInfoVo.getDataType(), obj);
                } catch (Exception e) {
                    values[i] = null;
                }
            }
            batchArgs.add(values);
        }
        jdbcTemplate.batchUpdate(insertSql, batchArgs);
    }

    private boolean hasImportColumn(FieldInfoVo fieldInfoVo, Map<String, Integer> titleMap) {
        if (titleMap.containsKey(fieldInfoVo.getFieldName()) || titleMap.containsKey(fieldInfoVo.getFieldDisplay())) {
            return true;
        }
        return fieldInfoVo.getCellIndex() != null && titleMap.containsValue(fieldInfoVo.getCellIndex());
    }

    @Override
    @Transactional
    public void importData(Long tableId, List<Map<String, String>> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        TableInfoVo tableInfoVo = tableInfoService.queryById(tableId);
        if (tableInfoVo == null) {
            throw new RuntimeException("找不到对应数据源信息");
        }
        List<FieldInfoVo> fieldInfoVos = fieldInfoService.queryListByTableId(tableInfoVo.getId());
        tableInfoVo.setFieldInfoList(fieldInfoVos);

        doBeforeImport(tableInfoVo, list);
        fillPeriodFromFields(tableInfoVo, list);

        List<FieldInfoVo> insertFields = fieldInfoVos.stream()
            .filter(f -> !"id".equals(f.getFieldName()))
            .filter(f -> !"create_time".equals(f.getFieldName()))
            .filter(f -> !"update_time".equals(f.getFieldName()))
            .filter(f -> !"period".equals(f.getFieldName()))
            .toList();
        String fieldNames = insertFields.stream()
            .map(f -> SqlHelper.quote(f.getFieldName()))
            .collect(java.util.stream.Collectors.joining(","));
        String placeholders = insertFields.stream()
            .map(f -> "?")
            .collect(java.util.stream.Collectors.joining(","));
        String sql = "INSERT INTO " + SqlHelper.quote(tableInfoVo.getTableName())
            + " (" + fieldNames + ") VALUES(" + placeholders + ")";

        List<Object[]> batchArgs = new ArrayList<>();
        for (Map<String, String> data : list) {
            Object[] values = new Object[insertFields.size()];
            int idx = 0;
            for (FieldInfoVo f : insertFields) {
                values[idx++] = FieldInfoUtil.convertVal(f.getDataType(), data.get(f.getFieldName()));
            }
            batchArgs.add(values);
        }
        jdbcTemplate.batchUpdate(sql, batchArgs);
    }

    private void doBeforeImport(TableInfoVo tableInfoVo, List<Map<String, String>> list) {
        // TIME_RANGE策略：先删除指定时间范围内的数据
        if (tableInfoVo.getDedupStrategy() == DedupStrategyEnum.TIME_RANGE) {
            // 由Controller在importFile中通过tableDataBo传入时间参数处理
        }
        // UNIQUE_KEY策略：依赖数据库唯一键，冲突时由 INSERT IGNORE / ON DUPLICATE KEY UPDATE 处理
    }

    /**
     * 从标记为PERIOD的字段中提取年月并设置到period字段
     */
    private void fillPeriodFromFields(TableInfoVo tableInfoVo, List<Map<String, String>> dataList) {
        List<FieldInfoVo> fieldInfoList = tableInfoVo.getFieldInfoList();
        if (fieldInfoList == null || fieldInfoList.isEmpty()) {
            return;
        }
        List<FieldInfoVo> periodFields = fieldInfoList.stream()
            .filter(f -> f.getFieldAttribute() == FieldAttributeEnum.PERIOD)
            .toList();
        if (periodFields.isEmpty()) {
            return;
        }
        String periodFieldName = periodFields.get(0).getFieldName();
        for (Map<String, String> row : dataList) {
            String val = row.get(periodFieldName);
            if (StrUtil.isNotBlank(val)) {
                String periodVal = FieldInfoUtil.extractYearMonth(val);
                if (periodVal != null) {
                    row.put("period", periodVal);
                }
            }
        }
    }

    @Override
    public List<Map<String, Object>> queryList(TableDataBo bo) {
        TableInfoVo tableInfoVo = tableInfoService.queryByIdOrTableNumber(bo.getTableId(), bo.getTableNumber());
        List<FieldInfoVo> fieldInfos = fieldInfoService.queryListByTableId(tableInfoVo.getId());
        PageQuery pageQuery = new PageQuery(bo.getPageSize() != null ? bo.getPageSize() : 10000, bo.getPageNo() != null ? bo.getPageNo() : 1);
        Page<Map<String, Object>> page = tableDataMapper.queryDataPageList(bo, tableInfoVo, fieldInfos, pageQuery.build());
        return page.getRecords();
    }

    @Override
    public ImportResult importFile(MultipartFile file, TableInfoVo tableInfoVo, TableDataBo tableDataBo) {
        tableInfoVo.setFieldInfoList(fieldInfoService.queryListByTableId(tableInfoVo.getId()));

        if (tableDataBo.getSheetIndex() != null) {
            tableInfoVo.setSheetIndex(tableDataBo.getSheetIndex());
        }
        if (tableDataBo.getTitleRowStart() != null) {
            tableInfoVo.setTitleRowStart(tableDataBo.getTitleRowStart());
        }
        if (tableDataBo.getDataRowStart() != null) {
            tableInfoVo.setDataRowStart(tableDataBo.getDataRowStart());
        }
        if (StrUtil.isNotEmpty(tableDataBo.getEncoding())) {
            tableInfoVo.setEncoding(tableDataBo.getEncoding());
        }

        // TIME_RANGE策略：导入前删除指定时间范围数据
        if (tableInfoVo.getDedupStrategy() == DedupStrategyEnum.TIME_RANGE && tableDataBo.getBeginDate() != null && tableDataBo.getEndDate() != null) {
            // 假设动态表中有import_time字段
            String deleteSql = "DELETE FROM " + SqlHelper.quote(tableInfoVo.getTableName()) + " WHERE import_time BETWEEN ? AND ?";
            List<Object> params = new ArrayList<>();
            params.add(tableDataBo.getBeginDate().atStartOfDay());
            params.add(tableDataBo.getEndDate().plusDays(1).atStartOfDay());
            if (tableDataBo.getSiteId() != null) {
                deleteSql += " AND site_id = ?";
                params.add(tableDataBo.getSiteId());
            }
            int deleted = jdbcTemplate.update(deleteSql, params.toArray());
            log.info("TIME_RANGE去重：删除 {} 条旧数据", deleted);
        }

        MyRowHandler rowHandler = myRowHandlerFactory.getMyRowHandler(tableInfoVo, tableDataBo, this::importData);
        MyReader myReader = ReaderFactory.getMyReader(file, rowHandler);
        try {
            myReader.start();
            String errorMsg = rowHandler.getErrorMsg();
            Integer totalCount = rowHandler.getTotalCount();
            if (StrUtil.isNotEmpty(errorMsg)) {
                return ImportResult.fail(errorMsg, totalCount);
            }
            return ImportResult.success(totalCount);
        } catch (Exception e) {
            log.error("导入失败", e);
            return ImportResult.fail("导入失败: " + e.getMessage());
        }
    }

    @Override
    public int deleteWithValidByIds(List<Long> ids, Long tableId, boolean b) {
        TableInfoVo tableInfoVo = tableInfoService.queryById(tableId);
        if (tableInfoVo == null) {
            throw new RuntimeException("数据表信息不存在");
        }
        for (Long id : ids) {
            jdbcTemplate.update(SqlHelper.buildDeleteById(tableInfoVo.getTableName()), id);
        }
        return ids.size();
    }

    @Override
    public int deleteByBatchNo(Long tableId, String batchNo) {
        TableInfoVo tableInfoVo = tableInfoService.queryById(tableId);
        if (tableInfoVo == null) {
            throw new RuntimeException("数据表信息不存在");
        }
        return jdbcTemplate.update(SqlHelper.buildDeleteByBatchNo(tableInfoVo.getTableName()), batchNo);
    }

    @Override
    public void exportData(TableDataBo bo, HttpServletResponse response) {
        TableInfoVo tableInfoVo = tableInfoService.queryByIdOrTableNumber(bo.getTableId(), bo.getTableNumber());
        if (tableInfoVo == null) {
            throw new RuntimeException("数据表信息不存在");
        }
        List<FieldInfoVo> fieldInfos = fieldInfoService.queryListByTableId(tableInfoVo.getId());
        bo.setTableId(tableInfoVo.getId());
        List<Map<String, Object>> dataList = queryList(bo);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + tableInfoVo.getTableDisplay() + ".csv");
        response.setCharacterEncoding("UTF-8");
        // 写入BOM头，确保Excel正确识别UTF-8
        response.setHeader("Pragma", "no-cache");

        try {
            // BOM for UTF-8
            response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
            StringBuilder sb = new StringBuilder();

            // 表头
            List<FieldInfoVo> visibleFields = fieldInfos.stream()
                .filter(f -> f.getIsShow() == null || f.getIsShow())
                .toList();
            for (int i = 0; i < visibleFields.size(); i++) {
                sb.append(escapeCsv(visibleFields.get(i).getFieldDisplay() != null
                    ? visibleFields.get(i).getFieldDisplay() : visibleFields.get(i).getFieldName()));
                if (i < visibleFields.size() - 1) sb.append(",");
            }
            sb.append("\n");
            response.getOutputStream().write(sb.toString().getBytes("UTF-8"));

            // 数据行
            for (Map<String, Object> row : dataList) {
                sb.setLength(0);
                for (int i = 0; i < visibleFields.size(); i++) {
                    Object val = row.get(visibleFields.get(i).getFieldName());
                    sb.append(escapeCsv(val != null ? val.toString() : ""));
                    if (i < visibleFields.size() - 1) sb.append(",");
                }
                sb.append("\n");
                response.getOutputStream().write(sb.toString().getBytes("UTF-8"));
            }
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("导出CSV失败", e);
            throw new RuntimeException("导出CSV失败", e);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

}
