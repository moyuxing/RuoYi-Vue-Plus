package org.dromara.finance.service.impl;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.service.ITableInfoService;
import org.dromara.finance.domain.vo.FinParseRuleDetailVo;
import org.dromara.finance.domain.vo.FinParseRuleVo;
import org.dromara.finance.service.IFinParseExecutorService;
import org.dromara.finance.service.IFinParseHandler;
import org.dromara.finance.service.IFinParseRuleService;
import org.dromara.finance.utils.ConditionJsonParser;
import org.dromara.finance.utils.ExpressionParser;
import org.dromara.finance.utils.SqlHelper;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 费用解析执行器Service实现
 * 核心：将解析规则转换为 INSERT INTO ... SELECT SQL 并执行
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class FinParseExecutorServiceImpl implements IFinParseExecutorService {

    private final IFinParseRuleService ruleService;
    private final ITableInfoService tableInfoService;
    private final JdbcTemplate jdbcTemplate;
    private final ApplicationContext applicationContext;

    @Override
    public int execute(Long ruleId) {
        return executeByPeriod(ruleId, null);
    }

    @Override
    public int executeByPeriod(Long ruleId, String period) {
        FinParseRuleVo rule = ruleService.queryById(ruleId);
        if (rule == null) {
            throw new RuntimeException("解析规则不存在: " + ruleId);
        }

        TableInfoVo tableInfo = tableInfoService.queryById(rule.getTableId());
        if (tableInfo == null) {
            throw new RuntimeException("数据源表不存在: " + rule.getTableId());
        }

        // 有自定义处理器时委托给 handler
        if (StrUtil.isNotBlank(rule.getHandlerBean())) {
            IFinParseHandler handler = applicationContext.getBean(rule.getHandlerBean(), IFinParseHandler.class);
            log.info("规则 [{}] 使用自定义处理器: {}", rule.getRuleName(), rule.getHandlerBean());
            return handler.handle(rule, tableInfo, period);
        }

        // 配置型规则：遍历明细，组装 INSERT INTO ... SELECT 执行
        String sourceTable = SqlHelper.quote(tableInfo.getTableName());
        List<FinParseRuleDetailVo> details = rule.getDetailList();

        if (details == null || details.isEmpty()) {
            log.warn("规则 [{}] 没有配置明细，跳过解析", rule.getRuleName());
            return 0;
        }

        int totalInserted = 0;

        for (FinParseRuleDetailVo detail : details) {
            String sql = buildInsertSql(rule, detail, sourceTable, period);
            log.info("执行解析SQL: \n{}", sql);
            try {
                int count = jdbcTemplate.update(sql);
                log.info("规则明细 [expenseTypeId={}] 生成了 {} 条财务明细", detail.getExpenseTypeId(), count);
                totalInserted += count;
            } catch (Exception e) {
                log.error("解析执行失败 [ruleId={}, detailId={}]: {}", ruleId, detail.getDetailId(), e.getMessage(), e);
                throw new RuntimeException("解析执行失败: " + e.getMessage(), e);
            }
        }

        return totalInserted;
    }

    /**
     * 构建 INSERT INTO fin_expense_detail SELECT ... FROM sourceTable 语句
     */
    private String buildInsertSql(FinParseRuleVo rule, FinParseRuleDetailVo detail,
                                   String sourceTable, String period) {
        StringBuilder sb = new StringBuilder();

        // 目标字段
        String targetDateExpr = buildDateExpression(detail);
        String targetAmountExpr = ExpressionParser.parse(detail.getAmountExpression());
        String targetCurrencyExpr = ExpressionParser.parseCurrency(detail.getCurrencyField());

        // WHERE 条件：业务条件 + 排重条件 + period条件
        String bizCondition = ConditionJsonParser.parse(detail.getConditionJson());
        String whereClause = buildWhereClause(rule.getRuleId(), rule.getTableId(), bizCondition, sourceTable, period);

        sb.append("INSERT INTO fin_expense_detail (")
          .append("expense_type_id, occur_date, amount, currency_code, ")
          .append("source_table_id, source_record_id, rule_id, store_id, ")
          .append("create_time")
          .append(")\n")
          .append("SELECT ")
          .append(detail.getExpenseTypeId()).append(", ")
          .append(targetDateExpr).append(", ")
          .append("(").append(targetAmountExpr).append("), ")
          .append(targetCurrencyExpr).append(", ")
          .append(rule.getTableId()).append(", ")
          .append("id, ")
          .append(rule.getRuleId()).append(", ")
          .append(SqlHelper.quote("site_id")).append(", ")
          .append("NOW()")
          .append("\nFROM ").append(sourceTable)
          .append("\nWHERE ").append(whereClause);

        return sb.toString();
    }

    /**
     * 构建日期表达式
     */
    private String buildDateExpression(FinParseRuleDetailVo detail) {
        if (StrUtil.isNotBlank(detail.getDateExpression())) {
            return ExpressionParser.parse(detail.getDateExpression());
        }
        if (StrUtil.isNotBlank(detail.getDateField())) {
            return ExpressionParser.parse("{" + detail.getDateField() + "}");
        }
        throw new RuntimeException("规则明细 [detailId=" + detail.getDetailId() + "] 未配置日期字段");
    }

    /**
     * 构建 WHERE 子句：业务条件 + 排重 + period
     */
    private String buildWhereClause(Long ruleId, Long tableId, String bizCondition,
                                     String sourceTable, String period) {
        StringBuilder sb = new StringBuilder();

        // 1. 业务条件
        sb.append("(").append(bizCondition).append(")");

        // 2. 排重：排除已解析过的源记录
        sb.append("\n  AND NOT EXISTS (")
          .append("SELECT 1 FROM fin_expense_detail ed ")
          .append("WHERE ed.source_table_id = ").append(tableId)
          .append(" AND ed.source_record_id = ").append(sourceTable).append(".id")
          .append(" AND ed.rule_id = ").append(ruleId)
          .append(")");

        // 3. period 过滤
        if (StrUtil.isNotBlank(period)) {
            sb.append("\n  AND ").append(SqlHelper.quote("period")).append(" = '").append(period).append("'");
        }

        return sb.toString();
    }

}
