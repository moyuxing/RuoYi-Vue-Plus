package org.dromara.finance.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.finance.domain.FinParseRuleDetail;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 费用解析规则明细视图对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = FinParseRuleDetail.class)
public class FinParseRuleDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long detailId;

    private Long ruleId;

    private Long expenseTypeId;

    private String expenseTypeName;

    private String dateField;

    private String dateExpression;

    private String amountExpression;

    private String currencyField;

    private String conditionJson;

    private Integer orderNum;

    private LocalDateTime createTime;

}
