package org.dromara.finance.utils;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 条件表达式JSON解析器
 * 将 condition_json 转换为 SQL WHERE 子句
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class ConditionJsonParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 解析条件JSON为SQL WHERE子句（不含WHERE关键字）
     *
     * @param conditionJson 条件JSON字符串
     * @return SQL WHERE条件，无匹配返回 "1=1"
     */
    public static String parse(String conditionJson) {
        if (StrUtil.isBlank(conditionJson)) {
            return "1=1";
        }
        try {
            JsonNode root = MAPPER.readTree(conditionJson);
            StringBuilder sb = new StringBuilder();
            parseNode(root, sb);
            String result = sb.toString().trim();
            return StrUtil.isNotEmpty(result) ? result : "1=1";
        } catch (Exception e) {
            throw new RuntimeException("解析条件JSON失败: " + conditionJson, e);
        }
    }

    private static void parseNode(JsonNode node, StringBuilder sb) {
        if (node.has("logic")) {
            // 逻辑组（AND/OR）
            String logic = node.get("logic").asText();
            JsonNode filters = node.get("filters");
            if (filters != null && filters.isArray() && filters.size() > 0) {
                sb.append("(");
                for (int i = 0; i < filters.size(); i++) {
                    if (i > 0) {
                        sb.append(" ").append(logic).append(" ");
                    }
                    parseNode(filters.get(i), sb);
                }
                sb.append(")");
            }
        } else {
            // 叶子节点：单个条件
            parseLeaf(node, sb);
        }
    }

    private static void parseLeaf(JsonNode node, StringBuilder sb) {
        String field = node.get("field").asText();
        String op = node.has("op") ? node.get("op").asText() : "=";
        JsonNode valueNode = node.get("value");

        String quotedField = SqlHelper.quote(field);

        switch (op.toUpperCase()) {
            case "IS NULL":
                sb.append(quotedField).append(" IS NULL");
                break;
            case "IS NOT NULL":
                sb.append(quotedField).append(" IS NOT NULL");
                break;
            case "IN":
            case "NOT IN":
                sb.append(quotedField).append(" ").append(op).append(" (");
                List<String> inValues = parseArrayValues(valueNode);
                sb.append(String.join(", ", inValues));
                sb.append(")");
                break;
            case "BETWEEN":
                List<String> betweenValues = parseArrayValues(valueNode);
                if (betweenValues.size() >= 2) {
                    sb.append(quotedField).append(" BETWEEN ").append(betweenValues.get(0))
                        .append(" AND ").append(betweenValues.get(1));
                }
                break;
            default:
                // =, !=, >, <, >=, <=, LIKE, NOT LIKE
                sb.append(quotedField).append(" ").append(op).append(" ").append(formatValue(valueNode));
                break;
        }
    }

    private static List<String> parseArrayValues(JsonNode valueNode) {
        List<String> result = new ArrayList<>();
        if (valueNode != null && valueNode.isArray()) {
            for (JsonNode item : valueNode) {
                result.add(formatValue(item));
            }
        }
        return result;
    }

    private static String formatValue(JsonNode valueNode) {
        if (valueNode == null || valueNode.isNull()) {
            return "NULL";
        }
        if (valueNode.isTextual()) {
            return SqlHelper.quoteValue(valueNode.asText());
        }
        if (valueNode.isNumber()) {
            return valueNode.asText();
        }
        if (valueNode.isBoolean()) {
            return valueNode.asBoolean() ? "TRUE" : "FALSE";
        }
        return SqlHelper.quoteValue(valueNode.asText());
    }

}
