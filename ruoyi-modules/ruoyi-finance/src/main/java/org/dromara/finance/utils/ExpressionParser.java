package org.dromara.finance.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 表达式解析器
 * 将 {fieldName} 形式转换为 SQL 中带双引号的字段引用
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class ExpressionParser {

    private static final Pattern FIELD_PATTERN = Pattern.compile("\\{([^}]+)\\}");

    /**
     * 解析字段表达式：{field} → "field"
     * 非 {field} 部分保持原样（数字、运算符等）
     *
     * @param expression 原始表达式，如 "{gross} - {refund} + 10"
     * @return SQL 表达式，如 ""gross" - "refund" + 10"
     */
    public static String parse(String expression) {
        if (expression == null || expression.isEmpty()) {
            return expression;
        }
        Matcher matcher = FIELD_PATTERN.matcher(expression);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String fieldName = matcher.group(1).trim();
            matcher.appendReplacement(sb, Matcher.quoteReplacement(SqlHelper.quote(fieldName)));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * 解析币种字段：{field} → "field"，纯文本 → 'value'
     */
    public static String parseCurrency(String currencyField) {
        if (currencyField == null || currencyField.isEmpty()) {
            return "NULL";
        }
        if (currencyField.startsWith("{") && currencyField.endsWith("}")) {
            return parse(currencyField);
        }
        // 纯文本常量，加单引号
        return "'" + currencyField.replace("'", "''") + "'";
    }

}
