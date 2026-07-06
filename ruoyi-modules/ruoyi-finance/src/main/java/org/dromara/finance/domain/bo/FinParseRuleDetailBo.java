package org.dromara.finance.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.finance.domain.FinParseRuleDetail;

import java.io.Serial;
import java.io.Serializable;

/**
 * 费用解析规则明细业务对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = FinParseRuleDetail.class, reverseConvertGenerate = false)
public class FinParseRuleDetailBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @NotNull(message = "明细ID不能为空", groups = {EditGroup.class})
    private Long detailId;

    /**
     * 所属规则ID
     */
    private Long ruleId;

    /**
     * 目标费用类型
     */
    @NotNull(message = "费用类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long expenseTypeId;

    /**
     * 日期字段名
     */
    private String dateField;

    /**
     * 日期表达式
     */
    private String dateExpression;

    /**
     * 金额表达式
     */
    @NotBlank(message = "金额表达式不能为空", groups = {AddGroup.class, EditGroup.class})
    private String amountExpression;

    /**
     * 币种字段名（或常量）
     */
    private String currencyField;

    /**
     * 条件表达式树（JSON）
     */
    private String conditionJson;

    /**
     * 匹配优先级
     */
    private Integer orderNum;

}
