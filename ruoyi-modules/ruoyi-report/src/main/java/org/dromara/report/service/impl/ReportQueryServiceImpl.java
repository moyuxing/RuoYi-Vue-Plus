package org.dromara.report.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.report.domain.vo.ReportDefinitionVo;
import org.dromara.report.mapper.ReportDefinitionMapper;
import org.dromara.report.service.IReportQueryService;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 报表查询执行Service实现
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ReportQueryServiceImpl implements IReportQueryService {

    private final JdbcTemplate jdbcTemplate;
    private final ReportSqlGuard sqlGuard;
    private final ReportDefinitionMapper definitionMapper;

    /**
     * 查询超时秒数
     */
    private static final int QUERY_TIMEOUT_SECONDS = 30;

    @Override
    public Map<String, Object> executeQuery(String sql, Map<String, Object> params) {
        // 1. SQL安全校验并限制行数
        String safeSql = sqlGuard.validateAndLimit(sql);

        // 2. 执行查询
        try {
            // 设置查询超时
            jdbcTemplate.setQueryTimeout(QUERY_TIMEOUT_SECONDS);

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(safeSql);

            // 3. 提取列信息
            List<Map<String, Object>> columns = extractColumns(rows);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("columns", columns);
            result.put("rows", rows);
            result.put("totalCount", rows.size());

            log.info("报表查询成功，返回 {} 行数据", rows.size());
            return result;

        } catch (DataAccessException e) {
            log.error("报表查询执行失败: {}", e.getMessage());
            throw new IllegalArgumentException("查询执行失败: " + e.getMessage(), e);
        } finally {
            // 恢复默认超时
            jdbcTemplate.setQueryTimeout(-1);
        }
    }

    @Override
    public Map<String, Object> queryByReportId(Long reportId, Map<String, Object> params) {
        ReportDefinitionVo definition = definitionMapper.selectVoById(reportId);
        if (definition == null) {
            throw new IllegalArgumentException("报表不存在: " + reportId);
        }

        String sql = definition.getQuerySql();

        // 简单参数替换：将 #{paramName} 替换为参数值
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                String placeholder = "#{" + entry.getKey() + "}";
                Object value = entry.getValue();
                if (value instanceof String) {
                    sql = sql.replace(placeholder, "'" + value.toString().replace("'", "''") + "'");
                } else {
                    sql = sql.replace(placeholder, String.valueOf(value));
                }
            }
        }

        return executeQuery(sql, params);
    }

    /**
     * 从查询结果中提取列信息（取第一行的key作为列名）
     */
    private List<Map<String, Object>> extractColumns(List<Map<String, Object>> rows) {
        List<Map<String, Object>> columns = new ArrayList<>();
        if (rows.isEmpty()) {
            return columns;
        }
        Map<String, Object> firstRow = rows.get(0);
        for (String key : firstRow.keySet()) {
            Map<String, Object> col = new LinkedHashMap<>();
            col.put("field", key);
            col.put("label", key);
            columns.add(col);
        }
        return columns;
    }

}
