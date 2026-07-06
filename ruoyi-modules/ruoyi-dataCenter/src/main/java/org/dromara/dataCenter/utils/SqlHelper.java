package org.dromara.dataCenter.utils;

import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.enums.DataProcessTypeEnum;
import org.dromara.dataCenter.domain.enums.DataTypeEnum;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;

import java.util.List;
import java.util.stream.Collectors;

/**
 * PostgreSQL SQL 工具类
 * 集中处理标识符引用、语法差异等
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
     * 获取数据类型定义（含默认值）
     */
    public static String getColumnDef(FieldInfo fieldInfo) {
        String typeStr;
        if (fieldInfo.getDataType() == DataTypeEnum.STRING) {
            int width = fieldInfo.getWidth() != null ? fieldInfo.getWidth() : 255;
            typeStr = "VARCHAR(" + width + ")";
        } else {
            typeStr = fieldInfo.getDataType().name;
        }
        return typeStr;
    }

    /**
     * 获取ID字段定义（PostgreSQL自增主键）
     */
    public static String getIdColumnDef() {
        return "BIGSERIAL";
    }

    /**
     * 获取DROP TABLE语句
     */
    public static String buildDropTable(String tableName) {
        return "DROP TABLE IF EXISTS " + quote(tableName);
    }

    /**
     * 获取DROP INDEX语句
     */
    public static String buildDropIndex(String indexName) {
        return "DROP INDEX IF EXISTS " + quote(indexName);
    }

    /**
     * 获取动态表唯一索引名（PostgreSQL 索引名在 schema 内全局唯一）
     */
    public static String buildUniqueIndexName(String tableName) {
        return "idx_" + tableName + "_unique_check";
    }

    /**
     * 获取COLUMN EXISTS查询（PostgreSQL版）
     */
    public static String buildColumnExistsSql() {
        return "SELECT COUNT(1) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = ? AND COLUMN_NAME = ?";
    }

    /**
     * 获取TABLE EXISTS查询（PostgreSQL版）
     */
    public static String buildTableExistsSql() {
        return "SELECT COUNT(1) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = current_schema() AND TABLE_NAME = ?";
    }

    /**
     * 获取INDEX EXISTS查询（PostgreSQL版）
     */
    public static String buildIndexExistsSql() {
        return "SELECT COUNT(1) FROM pg_indexes WHERE tablename = ? AND indexname = ?";
    }

    /**
     * 获取ALTER TABLE ADD COLUMN语句
     */
    public static String buildAddColumn(String tableName, String colName, String colDef) {
        return "ALTER TABLE " + quote(tableName) + " ADD COLUMN " + quote(colName) + " " + colDef;
    }

    /**
     * 获取ALTER TABLE DROP COLUMN语句
     */
    public static String buildDropColumn(String tableName, String colName) {
        return "ALTER TABLE " + quote(tableName) + " DROP COLUMN " + quote(colName);
    }

    /**
     * 获取ALTER TABLE ALTER COLUMN TYPE语句（PG不支持MODIFY COLUMN）
     */
    public static String buildAlterColumnType(String tableName, String colName, String newType) {
        return "ALTER TABLE " + quote(tableName) + " ALTER COLUMN " + quote(colName)
            + " TYPE " + newType + " USING " + quote(colName) + "::" + newType;
    }

    /**
     * 获取CREATE UNIQUE INDEX语句
     */
    public static String buildCreateUniqueIndex(String indexName, String tableName, String colNames) {
        return "CREATE UNIQUE INDEX " + quote(indexName) + " ON " + quote(tableName) + " (" + colNames + ")";
    }

    /**
     * 构建DELETE语句（by ID）
     */
    public static String buildDeleteById(String tableName) {
        return "DELETE FROM " + quote(tableName) + " WHERE id = ?";
    }

    /**
     * 构建DELETE语句（by batch_no）
     */
    public static String buildDeleteByBatchNo(String tableName) {
        return "DELETE FROM " + quote(tableName) + " WHERE batch_no = ?";
    }

    /**
     * 构建INSERT语句（兼容旧调用）
     */
    public static String buildInsert(String tableName, String fieldNames, String placeholders, boolean ignore) {
        if (ignore) {
            return "INSERT INTO " + quote(tableName) + " (" + fieldNames + ") VALUES (" + placeholders + ") ON CONFLICT DO NOTHING";
        }
        return "INSERT INTO " + quote(tableName) + " (" + fieldNames + ") VALUES (" + placeholders + ")";
    }

    /**
     * 构建INSERT语句（含去重策略+冲突处理）
     *
     * @param tableName       表名
     * @param fieldNames      字段名列表（已quoted）
     * @param placeholders    占位符列表
     * @param dedupStrategy   去重策略
     * @param dataProcessType 冲突处理方式（SKIP/COVER，仅UNIQUE_KEY时生效）
     * @param allFields       所有插入字段（用于COVER模式获取唯一键+生成SET子句）
     */
    public static String buildInsert(String tableName, String fieldNames, String placeholders,
                                     DedupStrategyEnum dedupStrategy, DataProcessTypeEnum dataProcessType,
                                     List<FieldInfoVo> allFields) {
        if (!DedupStrategyEnum.UNIQUE_KEY.equals(dedupStrategy)) {
            return "INSERT INTO " + quote(tableName) + " (" + fieldNames + ") VALUES (" + placeholders + ")";
        }
        // COVER模式：唯一键冲突时用新值覆盖
        if (DataProcessTypeEnum.COVER.equals(dataProcessType)) {
            List<FieldInfoVo> uniqueFields = allFields.stream()
                .filter(f -> Boolean.TRUE.equals(f.getIsUnique()))
                .toList();
            if (!uniqueFields.isEmpty()) {
                return buildInsertCover(tableName, fieldNames, placeholders, uniqueFields, allFields);
            }
        }
        // SKIP模式（默认）：唯一键冲突时跳过
        return "INSERT INTO " + quote(tableName) + " (" + fieldNames + ") VALUES (" + placeholders + ") ON CONFLICT DO NOTHING";
    }

    /**
     * 构建INSERT ... ON CONFLICT DO UPDATE语句（COVER模式）
     * 当唯一键冲突时，用新值覆盖旧值
     *
     * @param tableName    表名
     * @param fieldNames   字段名列表（已quoted）
     * @param placeholders 占位符列表
     * @param uniqueFields 唯一键字段列表
     * @param allFields    所有插入字段列表（用于生成SET子句，排除唯一键字段）
     */
    public static String buildInsertCover(String tableName, String fieldNames, String placeholders,
                                          List<FieldInfoVo> uniqueFields, List<FieldInfoVo> allFields) {
        String conflictTarget = uniqueFields.stream()
            .map(f -> quote(f.getFieldName()))
            .collect(Collectors.joining(", "));

        String updateSet = allFields.stream()
            .filter(f -> !Boolean.TRUE.equals(f.getIsUnique()))
            .map(f -> quote(f.getFieldName()) + " = EXCLUDED." + quote(f.getFieldName()))
            .collect(Collectors.joining(", "));

        return "INSERT INTO " + quote(tableName) + " (" + fieldNames + ") VALUES (" + placeholders
            + ") ON CONFLICT (" + conflictTarget + ") DO UPDATE SET " + updateSet;
    }
}
