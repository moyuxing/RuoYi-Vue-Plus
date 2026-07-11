package org.dromara.report.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.report.service.IReportDataSourceService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据源元数据Controller
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/report/dataSource")
public class ReportDataSourceController extends BaseController {

    private final IReportDataSourceService dataSourceService;

    /**
     * 列出所有可用数据源表
     */
    @SaCheckPermission("report:dataSource:list")
    @GetMapping("/tables")
    public R<List<Map<String, Object>>> listTables() {
        return R.ok(dataSourceService.listAvailableTables());
    }

    /**
     * 列出数据中心已有数据表
     */
    @SaCheckPermission("report:dataSource:list")
    @GetMapping("/dataCenter/tables")
    public R<List<Map<String, Object>>> listDataCenterTables() {
        return R.ok(dataSourceService.listDataCenterTables());
    }

    /**
     * 获取表字段元数据
     */
    @SaCheckPermission("report:dataSource:list")
    @GetMapping("/schema/{tableName}")
    public R<List<Map<String, Object>>> getSchema(@PathVariable String tableName) {
        return R.ok(dataSourceService.getTableSchema(tableName));
    }

    /**
     * 获取数据中心表字段元数据
     */
    @SaCheckPermission("report:dataSource:list")
    @GetMapping("/dataCenter/schema/{tableName}")
    public R<List<Map<String, Object>>> getDataCenterSchema(@PathVariable String tableName) {
        return R.ok(dataSourceService.getDataCenterTableSchema(tableName));
    }

    /**
     * 同步数据库表结构
     */
    @SaCheckPermission("report:dataSource:list")
    @PostMapping("/sync/{tableName}")
    public R<Void> syncSchema(@PathVariable String tableName) {
        dataSourceService.syncFromInformationSchema(tableName);
        return R.ok();
    }

    /**
     * 将数据中心表同步到报表数据源
     */
    @SaCheckPermission("report:dataSource:list")
    @PostMapping("/dataCenter/sync/{tableName}")
    public R<Map<String, Object>> syncDataCenterTable(@PathVariable String tableName) {
        return R.ok(dataSourceService.syncDataCenterTableToReportDataSource(tableName));
    }

}
