package org.dromara.dataCenter.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * 数据类型枚举
 *
 * @author ZDD
 * @date 2026-07-01
 */
public enum DataTypeEnum {
    INT("INTEGER"),
    LONG("BIGINT"),
    DOUBLE("DOUBLE PRECISION"),
    BIG_DECIMAL("DECIMAL(24,6)"),
    DATE("DATE"),
    DATETIME("TIMESTAMP"),
    STRING("VARCHAR"),
    BOOLEAN("BOOLEAN");

    @EnumValue
    @JsonValue
    public final String name;

    DataTypeEnum(String name) {
        this.name = name;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static DataTypeEnum fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (DataTypeEnum dataType : values()) {
            if (dataType.name.equalsIgnoreCase(normalized) || dataType.name().equalsIgnoreCase(normalized)) {
                return dataType;
            }
        }
        switch (normalized.toUpperCase(Locale.ROOT)) {
            case "DECIMAL":
            case "NUMERIC":
            case "NUMERIC(24,6)":
                return BIG_DECIMAL;
            case "TIMESTAMP WITHOUT TIME ZONE":
                return DATETIME;
            case "TEXT":
                return STRING;
            case "FLOAT8":
                return DOUBLE;
            case "BOOL":
                return BOOLEAN;
            default:
                throw new IllegalArgumentException("Unsupported data type: " + value);
        }
    }
}
