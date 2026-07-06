package org.dromara.finance.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 费用解析规则明细对象 fin_parse_rule_detail
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@TableName("fin_parse_rule_detail")
public class FinParseRuleDetail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @TableId(value = "detail_id")
    private Long detailId;

    /**
     * 所属规则ID
     */
    private Long ruleId;

    /**
     * 目标费用类型（base_expense_type.expense_type_id）
     */
    private Long expenseTypeId;

    /**
     * 日期字段名（简单场景）
     */
    private String dateField;

    /**
     * 日期表达式（复杂场景，如字段拼接）
     */
    private String dateExpression;

    /**
     * 金额表达式（支持 {字段名} 四则运算）
     */
    private String amountExpression;

    /**
     * 币种字段名（或常量如CNY）
     */
    private String currencyField;

    /**
     * 条件表达式树（JSON，支持AND/OR嵌套）
     */
    private String conditionJson;

    /**
     * 匹配优先级
     */
    private Integer orderNum;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
