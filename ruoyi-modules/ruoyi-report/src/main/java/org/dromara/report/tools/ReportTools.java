package org.dromara.report.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.report.domain.bo.ReportDefinitionBo;
import org.dromara.report.service.IReportDataSourceService;
import org.dromara.report.service.IReportDefinitionService;
import org.dromara.report.service.IReportQueryService;
import org.dromara.report.service.IReportVueCodeService;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 报表中心 MCP 工具注册。
 * <p>
 * 使用 ToolCallback Bean 方式注册，避免 @Tool 注解被 Snail AI Agent 重复扫描。
 * 工具命名以 "report_" 为前缀，与 MCP 端点暴露一致。
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@Configuration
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
    @Bean
    public ToolCallback reportListAvailableTables() {
        Supplier<List<Map<String, Object>>> supplier = () -> {
            log.info("MCP Tool: report_listAvailableTables - 查询可用的数据源表");
            return dataSourceService.listAvailableTables();
        };
        return FunctionToolCallback.builder("report_listAvailableTables", supplier)
            .description("列出所有可用的数据源表，返回表名、中文别名、字段数量。用于AI了解可查询的数据范围。")
            .build();
    }

    /**
     * 获取指定表的字段元数据。
     * 供AI Agent生成正确的SQL查询。
     */
    @Bean
    public ToolCallback reportGetTableSchema() {
        Function<TableSchemaInput, List<Map<String, Object>>> function = input -> {
            log.info("MCP Tool: report_getTableSchema - tableName={}", input.tableName);
            return dataSourceService.getTableSchema(input.tableName);
        };
        return FunctionToolCallback.builder("report_getTableSchema", function)
            .description("获取指定数据表的所有字段信息，包括字段名、类型、中文含义、是否可作维度、关联信息。用于AI生成正确的SQL JOIN和字段引用。")
            .inputType(TableSchemaInput.class)
            .build();
    }

    /**
     * 执行SQL查询并返回结果。
     * 供AI Agent预览报表数据。
     */
    @Bean
    public ToolCallback reportExecuteQuery() {
        Function<SqlInput, Map<String, Object>> function = input -> {
            log.info("MCP Tool: report_executeQuery - SQL length={}", input.sql != null ? input.sql.length() : 0);
            return queryService.executeQuery(input.sql, input.params);
        };
        return FunctionToolCallback.builder("report_executeQuery", function)
            .description("安全执行SELECT查询SQL（经过安全校验，只允许SELECT），返回列信息和数据行。用于AI预览生成的报表数据。")
            .inputType(SqlInput.class)
            .build();
    }

    /**
     * 保存AI生成的报表定义。
     * 供AI Agent持久化用户满意的报表。
     */
    @Bean
    public ToolCallback reportSaveDefinition() {
        Function<ReportDefinitionBo, String> function = bo -> {
            log.info("MCP Tool: report_saveDefinition - name={}", bo.getName());
            Boolean success = definitionService.insertByBo(bo);
            return success ? "报表保存成功" : "报表保存失败";
        };
        return FunctionToolCallback.builder("report_saveDefinition", function)
            .description("保存AI生成的报表定义到数据库。报表名称、数据源类型、查询SQL和渲染配置JSON为必填。")
            .inputType(ReportDefinitionBo.class)
            .build();
    }

    /**
     * 同步数据源表结构。
     */
    @Bean
    public ToolCallback reportSyncTableSchema() {
        Function<TableSchemaInput, String> function = input -> {
            log.info("MCP Tool: report_syncTableSchema - tableName={}", input.tableName);
            dataSourceService.syncFromInformationSchema(input.tableName);
            return "表 " + input.tableName + " 结构同步完成";
        };
        return FunctionToolCallback.builder("report_syncTableSchema", function)
            .description("从数据库 information_schema 同步指定表的结构到元数据表，使AI可以了解该表的字段信息。")
            .inputType(TableSchemaInput.class)
            .build();
    }

    /**
     * 生成Vue组件代码的iframe预览HTML。
     * 供AI Agent生成复杂报表页面的可视化预览。
     */
    @Bean
    public ToolCallback reportGenerateVuePreview() {
        Function<VueCodeInput, String> function = input -> {
            log.info("MCP Tool: report_generateVuePreview - reportId={}, codeLength={}", input.reportId, input.vueCode != null ? input.vueCode.length() : 0);
            return vueCodeService.cacheAndGetPreviewUrl(input.reportId, input.vueCode);
        };
        return FunctionToolCallback.builder("report_generateVuePreview", function)
            .description("将AI生成的Vue单文件组件(SFC)代码转换为独立HTML预览页面。传入reportId和完整的Vue组件代码（含template/script/style），返回可访问的预览URL。用于复杂报表的沙箱预览。")
            .inputType(VueCodeInput.class)
            .build();
    }

    // ==================== 输入类型定义 ====================

    public record TableSchemaInput(String tableName) {
    }

    public record SqlInput(String sql, Map<String, Object> params) {
    }

    public record VueCodeInput(Long reportId, String vueCode) {
    }

}
