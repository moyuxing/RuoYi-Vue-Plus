package org.dromara.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.report.domain.ReportDataSource;
import org.dromara.report.mapper.ReportDataSourceMapper;
import org.dromara.report.service.IReportDataSourceService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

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
                return map;
            })
            .collect(Collectors.toList());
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
    public void syncFromInformationSchema(String tableName) {
        // 从 information_schema.columns 同步表结构
        String sql = """
            SELECT column_name, data_type, ordinal_position
            FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = ?
            ORDER BY ordinal_position
            """;

        List<Map<String, Object>> columns = jdbcTemplate.queryForList(sql, tableName);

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

}
