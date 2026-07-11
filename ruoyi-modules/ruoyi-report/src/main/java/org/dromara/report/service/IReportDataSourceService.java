package org.dromara.report.service;

import java.util.List;
import java.util.Map;

/**
 * 报表数据源元数据Service接口
 *
 * @author RuoYi
 * @date 2026-07-01
 */
public interface IReportDataSourceService {

    /**
     * 列出所有可用数据源表
     */
    List<Map<String, Object>> listAvailableTables();

    /**
     * 列出数据中心已有数据表
     */
    List<Map<String, Object>> listDataCenterTables();

    /**
     * 获取指定表的字段元数据
     */
    List<Map<String, Object>> getTableSchema(String tableName);

    /**
     * 获取数据中心指定表的字段元数据
     */
    List<Map<String, Object>> getDataCenterTableSchema(String tableName);

    /**
     * 同步数据库表结构到元数据表
     */
    void syncFromInformationSchema(String tableName);

    /**
     * 将数据中心表同步为报表可用数据源
     */
    Map<String, Object> syncDataCenterTableToReportDataSource(String tableName);

}
