package org.dromara.report.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * 报表SQL安全校验器。
 * <p>
 * 对AI生成的SQL进行多层安全校验，确保只允许安全的只读查询。
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@Component
public class ReportSqlGuard {

    /**
     * 禁止的SQL关键字（不区分大小写）
     */
    private static final Set<String> FORBIDDEN_KEYWORDS = Set.of(
        "DROP", "DELETE", "UPDATE", "INSERT", "ALTER", "TRUNCATE", "CREATE",
        "EXEC", "EXECUTE", "CALL", "MERGE", "REPLACE", "LOAD", "COPY",
        "GRANT", "REVOKE", "SHUTDOWN", "VACUUM"
    );

    /**
     * 禁止的PostgreSQL危险函数
     */
    private static final Set<String> FORBIDDEN_FUNCTIONS = Set.of(
        "pg_read_file", "pg_read_binary_file", "pg_ls_dir", "pg_file_write",
        "pg_file_rename", "pg_file_unlink", "pg_file_mkdir", "lo_import",
        "lo_export", "pg_sleep", "pg_terminate_backend", "pg_cancel_backend",
        "pg_reload_conf", "pg_rotate_logfile", "current_setting",
        "set_config", "pg_advisory_lock", "pg_advisory_unlock"
    );

    /**
     * SELECT语句正则
     */
    private static final Pattern SELECT_PATTERN = Pattern.compile(
        "^\\s*SELECT\\s+.*", Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    /**
     * 最大返回行数
     */
    public static final int MAX_ROWS = 10000;

    /**
     * 校验SQL安全性。
     *
     * @param sql 待校验的SQL
     * @throws IllegalArgumentException 如果SQL不安全
     */
    public void validate(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL不能为空");
        }

        String upperSql = sql.toUpperCase().trim();

        // 1. 必须是SELECT语句
        if (!SELECT_PATTERN.matcher(sql).matches()) {
            log.warn("SQL校验失败：非SELECT语句 -> {}", sql);
            throw new IllegalArgumentException("只允许执行SELECT查询语句");
        }

        // 2. 检查禁止的关键字
        for (String keyword : FORBIDDEN_KEYWORDS) {
            if (containsWord(upperSql, keyword)) {
                log.warn("SQL校验失败：包含禁止关键字 {} -> {}", keyword, sql);
                throw new IllegalArgumentException("SQL包含禁止的关键字: " + keyword);
            }
        }

        // 3. 检查禁止的危险函数
        for (String func : FORBIDDEN_FUNCTIONS) {
            if (upperSql.contains(func.toUpperCase())) {
                log.warn("SQL校验失败：包含危险函数 {} -> {}", func, sql);
                throw new IllegalArgumentException("SQL包含禁止的函数: " + func);
            }
        }
    }

    /**
     * 校验SQL并限制行数（自动追加LIMIT）。
     *
     * @param sql 原始SQL
     * @return 添加LIMIT后的安全SQL
     */
    public String validateAndLimit(String sql) {
        validate(sql);

        String trimmed = sql.trim();
        // 去掉末尾分号
        if (trimmed.endsWith(";")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }

        String upperSql = trimmed.toUpperCase();
        // 如果已有LIMIT子句，不再追加
        if (upperSql.contains("LIMIT ")) {
            return trimmed;
        }

        return trimmed + " LIMIT " + MAX_ROWS;
    }

    /**
     * 检查文本中是否包含独立单词（前后为空格/逗号/括号/开头结尾等边界）
     */
    private boolean containsWord(String text, String word) {
        int idx = text.indexOf(word);
        while (idx >= 0) {
            boolean leftOk = idx == 0 || !Character.isLetterOrDigit(text.charAt(idx - 1));
            boolean rightOk = idx + word.length() >= text.length()
                || !Character.isLetterOrDigit(text.charAt(idx + word.length()));
            if (leftOk && rightOk) {
                return true;
            }
            idx = text.indexOf(word, idx + 1);
        }
        return false;
    }

}
