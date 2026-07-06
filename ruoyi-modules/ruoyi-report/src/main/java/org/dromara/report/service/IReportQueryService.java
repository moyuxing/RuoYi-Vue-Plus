package org.dromara.report.service;

import java.util.List;
import java.util.Map;

/**
 * 报表查询执行Service接口
 *
 * @author RuoYi
 * @date 2026-07-01
 */
public interface IReportQueryService {

    /**
     * 执行报表查询SQL，返回结果
     *
     * @param sql    查询SQL
     * @param params 参数
     * @return 查询结果
     */
    Map<String, Object> executeQuery(String sql, Map<String, Object> params);

    /**
     * 执行报表查询SQL，返回结果（仅数据）
     *
     * @param reportId 报表ID
     * @param params   用户覆盖参数
     * @return 查询结果
     */
    Map<String, Object> queryByReportId(Long reportId, Map<String, Object> params);

}
