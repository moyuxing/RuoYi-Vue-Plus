package org.dromara.dataCenter.rowHandler.impl;

import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.util.StrUtil;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.rowHandler.MyRowHandler;

import java.util.*;

/**
 * 表结构解析处理器
 * 读取标题行和采样数据行，推断字段类型，用于预览和建表
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class ParseTableHandler implements MyRowHandler {

    /** 当前Sheet索引 */
    protected int sheetIndex;
    /** 标题行号（从1开始） */
    protected int titleRowStart;
    /** 数据起始行号（从1开始） */
    protected int dataRowStart;
    /** 采样行数 */
    protected int sampleSize;
    /** 标题映射（列名 → 列索引） */
    protected LinkedHashMap<String, Integer> titleMap = new LinkedHashMap<>();
    /** 采样数据列表（每列存储多个样本值） */
    protected LinkedHashMap<Integer, List<Object>> sampleData = new LinkedHashMap<>();
    /** 当前已采样行数 */
    protected int sampleCount = 0;

    public ParseTableHandler(Integer sheetIndex, Integer titleRowStart, Integer dataRowStart) {
        this(sheetIndex, titleRowStart, dataRowStart, 5);
    }

    public ParseTableHandler(Integer sheetIndex, Integer titleRowStart, Integer dataRowStart, int sampleSize) {
        this.sheetIndex = sheetIndex == null ? 0 : sheetIndex;
        this.titleRowStart = titleRowStart == null ? 1 : titleRowStart;
        this.dataRowStart = dataRowStart == null ? 2 : dataRowStart;
        this.sampleSize = sampleSize;
    }

    @Override
    public void handle(int sheetIndex, long rowIndex, List<Object> row) {
        if (sheetIndex != this.sheetIndex) {
            return;
        }
        // rowIndex 从0开始，titleRowStart从1开始
        int rowNum = (int) rowIndex + 1;
        if (rowNum == titleRowStart) {
            buildTitleMapFromExcel(row);
        } else if (rowNum >= dataRowStart && sampleCount < sampleSize) {
            collectSample(row);
            sampleCount++;
        }
        if (sampleCount >= sampleSize) {
            throw new RuntimeException("采样完成");
        }
    }

    @Override
    public void handle(CsvRow csvRow) {
        if (sampleCount >= sampleSize) {
            throw new RuntimeException("采样完成");
        }
        collectSampleFromCsv(csvRow);
        sampleCount++;
    }

    @Override
    public void doAfterAllAnalysed() {
        // 采样完成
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

    private void collectSample(List<Object> row) {
        for (int i = 0; i < row.size(); i++) {
            sampleData.computeIfAbsent(i, k -> new ArrayList<>()).add(row.get(i));
        }
    }

    private void collectSampleFromCsv(CsvRow csvRow) {
        for (int i = 0; i < csvRow.size(); i++) {
            sampleData.computeIfAbsent(i, k -> new ArrayList<>()).add(csvRow.get(i));
        }
    }

    @Override
    public LinkedHashMap<String, Integer> getTitleMap() {
        return titleMap;
    }

    /**
     * 获取采样数据（列索引 → 样本值列表）
     */
    public LinkedHashMap<Integer, List<Object>> getSampleData() {
        return sampleData;
    }

    @Override
    public List<LinkedHashMap<String, Object>> getErrorList() {
        return null;
    }

    @Override
    public String getErrorMsg() {
        return null;
    }

    @Override
    public TableInfoVo getTableInfoVo() {
        return null;
    }

    @Override
    public List<Map<String, Object>> getBatchDataList() {
        return new ArrayList<>();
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
        return null;
    }

    @Override
    public TableDataBo getTableDataBo() {
        return null;
    }

    @Override
    public Long getBatchNumber() {
        return null;
    }

    @Override
    public void afterRead() {
    }

    @Override
    public void beforeRead() {
    }
}
