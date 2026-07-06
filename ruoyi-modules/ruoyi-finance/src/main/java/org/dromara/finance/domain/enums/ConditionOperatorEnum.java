package org.dromara.finance.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 条件运算符枚举
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Getter
@AllArgsConstructor
public enum ConditionOperatorEnum {

    EQ("=", "等于"),
    NE("!=", "不等于"),
    GT(">", "大于"),
    LT("<", "小于"),
    GE(">=", "大于等于"),
    LE("<=", "小于等于"),
    IN("IN", "包含"),
    NOT_IN("NOT IN", "不包含"),
    LIKE("LIKE", "模糊匹配"),
    NOT_LIKE("NOT LIKE", "模糊排除"),
    IS_NULL("IS NULL", "为空"),
    IS_NOT_NULL("IS NOT NULL", "不为空"),
    BETWEEN("BETWEEN", "范围");

    private final String operator;
    private final String description;

}
