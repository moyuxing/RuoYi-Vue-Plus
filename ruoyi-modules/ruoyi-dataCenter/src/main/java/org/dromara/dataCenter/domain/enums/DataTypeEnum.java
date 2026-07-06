package org.dromara.dataCenter.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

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
}
