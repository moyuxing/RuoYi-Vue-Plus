package org.dromara.finance.utils;

/**
 * PostgreSQL SQL 工具类（财务中心）
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class SqlHelper {

    /**
     * 引用标识符（使用双引号，PostgreSQL标准）
     */
    public static String quote(String name) {
        return "\"" + name + "\"";
    }

    /**
     * 字段值引用（PostgreSQL单引号）
     */
    public static String quoteValue(String value) {
        if (value == null) {
            return "NULL";
        }
        return "'" + value.replace("'", "''") + "'";
    }

}
