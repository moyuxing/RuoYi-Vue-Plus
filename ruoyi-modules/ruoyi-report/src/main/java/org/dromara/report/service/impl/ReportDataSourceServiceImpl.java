package org.dromara.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.report.domain.ReportDataSource;
import org.dromara.report.mapper.ReportDataSourceMapper;
import org.dromara.report.service.IReportDataSourceService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据源元数据Service实现
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ReportDataSourceServiceImpl implements IReportDataSourceService {

    private final ReportDataSourceMapper baseMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<Map<String, Object>> listAvailableTables() {
        // 按表名去重，返回表名和中文别名
        List<ReportDataSource> all = baseMapper.selectList(new LambdaQueryWrapper<>());
        return all.stream()
            .collect(Collectors.groupingBy(ReportDataSource::getTableName))
            .entrySet().stream()
            .map(entry -> {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("tableName", entry.getKey());
                map.put("tableAlias", entry.getValue().get(0).getTableAlias());
                map.put("fieldCount", entry.getValue().size());
                map.put("sourceType", "REPORT");
                return map;
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> listDataCenterTables() {
        String sql = "SELECT t.id AS table_id, "
            + "t.table_name, "
            + "COALESCE(t.table_display, t.table_name) AS table_alias, "
            + "t.table_number, "
            + "t.remark, "
            + "COUNT(f.id) AS field_count "
            + "FROM data_center_table_info t "
            + "LEFT JOIN data_center_field_info f ON f.table_id = t.id "
            + "GROUP BY t.id, t.table_name, t.table_display, t.table_number, t.remark "
            + "ORDER BY t.create_time DESC, t.id DESC";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("tableId", row.get("table_id"));
            map.put("tableName", row.get("table_name"));
            map.put("tableAlias", row.get("table_alias"));
            map.put("tableNumber", row.get("table_number"));
            map.put("fieldCount", row.get("field_count"));
            map.put("sourceType", "DATA_CENTER");
            map.put("syncedToReport", hasReportDataSource(String.valueOf(row.get("table_name"))));
            map.put("remark", row.get("remark"));
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getTableSchema(String tableName) {
        List<ReportDataSource> fields = baseMapper.selectList(
            new LambdaQueryWrapper<ReportDataSource>()
                .eq(ReportDataSource::getTableName, tableName)
                .orderByAsc(ReportDataSource::getSortOrder)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (ReportDataSource ds : fields) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("fieldName", ds.getFieldName());
            map.put("fieldAlias", ds.getFieldAlias());
            map.put("fieldType", ds.getFieldType());
            map.put("isDimension", ds.getIsDimension());
            map.put("isMetric", ds.getIsMetric());
            map.put("joinInfo", ds.getJoinInfo());
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getDataCenterTableSchema(String tableName) {
        Map<String, Object> table = getDataCenterTable(tableName);
        Long tableId = asLong(table.get("id"));

        String sql = "SELECT field_name, "
            + "COALESCE(field_display, field_name) AS field_alias, "
            + "data_type, "
            + "cell_index, "
            + "width, "
            + "is_unique, "
            + "is_show, "
            + "is_not_null, "
            + "field_attribute, "
            + "sys_identifier "
            + "FROM data_center_field_info "
            + "WHERE table_id = ? "
            + "ORDER BY COALESCE(cell_index, 999999), id";

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, tableId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("fieldName", row.get("field_name"));
            map.put("fieldAlias", row.get("field_alias"));
            map.put("fieldType", row.get("data_type"));
            map.put("isDimension", !isMetricType(String.valueOf(row.get("data_type"))));
            map.put("isMetric", isMetricType(String.valueOf(row.get("data_type"))));
            map.put("isShow", row.get("is_show"));
            map.put("isUnique", row.get("is_unique"));
            map.put("isNotNull", row.get("is_not_null"));
            map.put("fieldAttribute", row.get("field_attribute"));
            map.put("sysIdentifier", row.get("sys_identifier"));
            result.add(map);
        }
        return result;
    }

    @Override
    public void syncFromInformationSchema(String tableName) {
        // 从 information_schema.columns 同步表结构
        String sql = "SELECT column_name, data_type, ordinal_position "
            + "FROM information_schema.columns "
            + "WHERE table_schema = 'public' AND table_name = ? "
            + "ORDER BY ordinal_position";

        List<Map<String, Object>> columns = jdbcTemplate.queryForList(sql, tableName);
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("数据库中未找到表: " + tableName);
        }

        for (Map<String, Object> col : columns) {
            String fieldName = (String) col.get("column_name");
            String fieldType = (String) col.get("data_type");

            // 检查是否已存在
            Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<ReportDataSource>()
                    .eq(ReportDataSource::getTableName, tableName)
                    .eq(ReportDataSource::getFieldName, fieldName)
            );

            if (count == 0) {
                ReportDataSource ds = new ReportDataSource();
                ds.setTableName(tableName);
                ds.setTableAlias(tableName);
                ds.setFieldName(fieldName);
                ds.setFieldAlias(fieldName);
                ds.setFieldType(fieldType);
                ds.setIsDimension(false);
                ds.setIsMetric(false);
                ds.setSortOrder((Integer) col.get("ordinal_position"));
                baseMapper.insert(ds);
                log.info("同步字段元数据: {}.{}", tableName, fieldName);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncDataCenterTableToReportDataSource(String tableName) {
        Map<String, Object> table = getDataCenterTable(tableName);
        Long tableId = asLong(table.get("id"));
        String realTableName = String.valueOf(table.get("table_name"));
        String tableAlias = String.valueOf(table.get("table_alias"));

        String sql = "SELECT field_name, "
            + "COALESCE(field_display, field_name) AS field_alias, "
            + "data_type, "
            + "cell_index, "
            + "is_show, "
            + "sys_identifier "
            + "FROM data_center_field_info "
            + "WHERE table_id = ? "
            + "ORDER BY COALESCE(cell_index, 999999), id";
        List<Map<String, Object>> fields = jdbcTemplate.queryForList(sql, tableId);
        if (fields.isEmpty()) {
            throw new IllegalArgumentException("数据中心表未配置字段: " + realTableName);
        }

        int inserted = 0;
        int updated = 0;
        int order = 0;
        for (Map<String, Object> field : fields) {
            String fieldName = String.valueOf(field.get("field_name"));
            String fieldType = normalizeFieldType(String.valueOf(field.get("data_type")));
            ReportDataSource entity = baseMapper.selectOne(
                new LambdaQueryWrapper<ReportDataSource>()
                    .eq(ReportDataSource::getTableName, realTableName)
                    .eq(ReportDataSource::getFieldName, fieldName)
            );

            if (entity == null) {
                entity = new ReportDataSource();
                entity.setTableName(realTableName);
                entity.setFieldName(fieldName);
                entity.setCreateTime(LocalDateTime.now());
                inserted++;
            } else {
                updated++;
            }

            entity.setTableAlias(tableAlias);
            entity.setFieldAlias(String.valueOf(field.get("field_alias")));
            entity.setFieldType(fieldType);
            entity.setIsMetric(isMetricType(fieldType));
            entity.setIsDimension(!isMetricType(fieldType));
            entity.setJoinInfo(null);
            entity.setSortOrder(order++);
            entity.setUpdateTime(LocalDateTime.now());

            if (entity.getId() == null) {
                baseMapper.insert(entity);
            } else {
                baseMapper.updateById(entity);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tableName", realTableName);
        result.put("tableAlias", tableAlias);
        result.put("fieldCount", fields.size());
        result.put("inserted", inserted);
        result.put("updated", updated);
        result.put("message", "数据中心表已同步到报表数据源");
        return result;
    }

    private Map<String, Object> getDataCenterTable(String tableName) {
        if (tableName == null || tableName.isBlank()) {
            throw new IllegalArgumentException("数据中心表名不能为空");
        }
        String sql = "SELECT id, "
            + "table_name, "
            + "COALESCE(table_display, table_name) AS table_alias, "
            + "table_number, "
            + "remark "
            + "FROM data_center_table_info "
            + "WHERE table_name = ? OR table_display = ? "
            + "ORDER BY CASE WHEN table_name = ? THEN 0 ELSE 1 END, id DESC "
            + "LIMIT 1";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, tableName, tableName, tableName);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("数据中心中未找到表: " + tableName);
        }
        return rows.get(0);
    }

    private boolean hasReportDataSource(String tableName) {
        Long count = baseMapper.selectCount(
            new LambdaQueryWrapper<ReportDataSource>().eq(ReportDataSource::getTableName, tableName)
        );
        return count != null && count > 0;
    }

    private boolean isMetricType(String fieldType) {
        String type = normalizeFieldType(fieldType);
        return type.contains("INT")
            || type.contains("DECIMAL")
            || type.contains("NUMERIC")
            || type.contains("DOUBLE")
            || type.contains("FLOAT")
            || type.contains("REAL");
    }

    private String normalizeFieldType(String fieldType) {
        if (fieldType == null || fieldType.isBlank()) {
            return "VARCHAR";
        }
        return fieldType.trim().toUpperCase();
    }

    private Long asLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.valueOf(String.valueOf(value));
    }

}
