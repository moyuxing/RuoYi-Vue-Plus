package org.dromara.report.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.report.domain.bo.ReportDefinitionBo;
import org.dromara.report.service.IReportDataSourceService;
import org.dromara.report.service.IReportDefinitionService;
import org.dromara.report.service.IReportQueryService;
import org.dromara.report.service.IReportVueCodeService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 报表中心 AI 工具注册。
 * <p>
 * 工具命名以 "report_" 为前缀，供 Snail AI 本地工具扫描和 MCP 端点复用。
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReportTools {

    private final IReportDataSourceService dataSourceService;
    private final IReportQueryService queryService;
    private final IReportDefinitionService definitionService;
    private final IReportVueCodeService vueCodeService;

    /**
     * 列出所有可用的数据源表。
     * 供AI Agent了解系统中有哪些表可用于报表查询。
     */
    @Tool(name = "report_listAvailableTables", description = "列出所有可用的数据源表，返回表名、中文别名、字段数量。用于AI了解可查询的数据范围。")
    public List<Map<String, Object>> reportListAvailableTables() {
        log.info("AI Tool: report_listAvailableTables - 查询可用的数据源表");
        return dataSourceService.listAvailableTables();
    }

    /**
     * 列出数据中心已有数据表。
     * 供AI Agent在报表数据源未同步时发现数据中心表。
     */
    @Tool(name = "report_listDataCenterTables", description = "列出数据中心已有数据表，返回表ID、真实表名、显示名称、字段数量、是否已同步为报表数据源。用于AI在报表数据源中找不到用户指定表时，继续检查数据中心表。")
    public List<Map<String, Object>> reportListDataCenterTables() {
        log.info("AI Tool: report_listDataCenterTables - 查询数据中心表");
        return dataSourceService.listDataCenterTables();
    }

    /**
     * 获取指定表的字段元数据。
     * 供AI Agent生成正确的SQL查询。
     */
    @Tool(name = "report_getTableSchema", description = "获取指定数据表的所有字段信息，包括字段名、类型、中文含义、是否可作维度、关联信息。用于AI生成正确的SQL JOIN和字段引用。")
    public List<Map<String, Object>> reportGetTableSchema(@ToolParam(description = "数据表名") String tableName) {
        log.info("AI Tool: report_getTableSchema - tableName={}", tableName);
        return dataSourceService.getTableSchema(tableName);
    }

    /**
     * 获取数据中心指定表的字段元数据。
     * 供AI Agent在同步前了解数据中心表结构。
     */
    @Tool(name = "report_getDataCenterTableSchema", description = "获取数据中心指定表的字段结构，支持传入真实表名或显示名称。返回字段名、显示名、类型、是否展示、是否系统字段等信息。用于AI在生成报表前了解数据中心表。")
    public List<Map<String, Object>> reportGetDataCenterTableSchema(@ToolParam(description = "数据中心表名或显示名称") String tableName) {
        log.info("AI Tool: report_getDataCenterTableSchema - tableName={}", tableName);
        return dataSourceService.getDataCenterTableSchema(tableName);
    }

    /**
     * 执行SQL查询并返回结果。
     * 供AI Agent预览报表数据。
     */
    @Tool(name = "report_executeQuery", description = "安全执行SELECT查询SQL（经过安全校验，只允许SELECT），返回列信息和数据行。用于AI预览生成的报表数据。")
    public Map<String, Object> reportExecuteQuery(@ToolParam(description = "SELECT 查询SQL") String sql,
                                                  @ToolParam(required = false, description = "SQL参数") Map<String, Object> params) {
        log.info("AI Tool: report_executeQuery - SQL length={}", sql != null ? sql.length() : 0);
        return queryService.executeQuery(sql, params);
    }

    /**
     * 保存AI生成的报表定义。
     * 供AI Agent持久化用户满意的报表。
     */
    @Tool(name = "report_saveDefinition", description = "保存AI生成的报表定义到数据库。报表名称、数据源类型、查询SQL和渲染配置JSON为必填。")
    public String reportSaveDefinition(ReportDefinitionBo bo) {
        log.info("AI Tool: report_saveDefinition - name={}", bo.getName());
        Boolean success = definitionService.insertByBo(bo);
        return success ? "报表保存成功" : "报表保存失败";
    }

    /**
     * 同步数据源表结构。
     */
    @Tool(name = "report_syncTableSchema", description = "从数据库 information_schema 同步指定表的结构到元数据表，使AI可以了解该表的字段信息。")
    public String reportSyncTableSchema(@ToolParam(description = "数据表名") String tableName) {
        log.info("AI Tool: report_syncTableSchema - tableName={}", tableName);
        dataSourceService.syncFromInformationSchema(tableName);
        return "表 " + tableName + " 结构同步完成";
    }

    /**
     * 将数据中心表同步为报表可用数据源。
     */
    @Tool(name = "report_syncDataCenterTable", description = "将数据中心表同步到报表数据源目录，支持传入真实表名或显示名称。同步后AI可使用report_getTableSchema和report_executeQuery生成报表。")
    public Map<String, Object> reportSyncDataCenterTable(@ToolParam(description = "数据中心表名或显示名称") String tableName) {
        log.info("AI Tool: report_syncDataCenterTable - tableName={}", tableName);
        return dataSourceService.syncDataCenterTableToReportDataSource(tableName);
    }

    /**
     * 生成Vue组件代码的iframe预览HTML。
     * 供AI Agent生成复杂报表页面的可视化预览。
     */
    @Tool(name = "report_generateVuePreview", description = "将AI生成的Vue单文件组件(SFC)代码转换为独立HTML预览页面。传入reportId和完整的Vue组件代码（含template/script/style），返回可访问的预览URL。用于复杂报表的沙箱预览。")
    public String reportGenerateVuePreview(@ToolParam(description = "报表ID") Long reportId,
                                           @ToolParam(description = "完整Vue单文件组件代码") String vueCode) {
        log.info("AI Tool: report_generateVuePreview - reportId={}, codeLength={}", reportId, vueCode != null ? vueCode.length() : 0);
        return vueCodeService.cacheAndGetPreviewUrl(reportId, vueCode);
    }

}
