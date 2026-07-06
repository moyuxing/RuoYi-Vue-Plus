package org.dromara.dataCenter.rowHandler;

import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvRowHandler;
import cn.hutool.poi.excel.sax.handler.RowHandler;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 行处理器接口
 * 同时实现 Hutool 的 RowHandler（Excel SAX回调）和 CsvRowHandler（CSV回调）
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface MyRowHandler extends RowHandler, CsvRowHandler {

    /**
     * 从Excel行构建标题映射
     */
    void buildTitleMapFromExcel(List<Object> row);

    /**
     * 从CSV行构建标题映射
     */
    void buildTitleMapFromCsv(List<String> row);

    /**
     * 获取导入失败的数据列表
     */
    List<LinkedHashMap<String, Object>> getErrorList();

    /**
     * 获取错误信息
     */
    String getErrorMsg();

    /**
     * 获取标题映射（列名 → 列索引）
     */
    LinkedHashMap<String, Integer> getTitleMap();

    /**
     * 获取关联的表信息
     */
    TableInfoVo getTableInfoVo();

    /**
     * 获取批量数据列表
     */
    List<Map<String, Object>> getBatchDataList();

    /**
     * 获取标题行号
     */
    Integer getTitleRowStart();

    /**
     * 获取数据起始行号
     */
    Integer getDataRowStart();

    /**
     * 获取总数据条数
     */
    Integer getTotalCount();

    /**
     * 获取导入参数
     */
    TableDataBo getTableDataBo();

    /**
     * 获取批次号
     */
    Long getBatchNumber();

    /**
     * 读取后回调
     */
    void afterRead();

    /**
     * 读取前回调
     */
    void beforeRead();

    /**
     * CSV读取完成后的回调（Excel SAX自动触发，CSV需手动调用）
     */
    void doAfterAllAnalysed();
}
