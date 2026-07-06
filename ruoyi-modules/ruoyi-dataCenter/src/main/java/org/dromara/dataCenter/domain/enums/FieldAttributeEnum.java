package org.dromara.dataCenter.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 字段属性枚举
 *
 * @author ZDD
 * @date 2026-07-01
 */
public enum FieldAttributeEnum {
    /** 普通字段 */
    NORMAL("NORMAL"),
    /** 店铺名称（导入时自动转换为site_id） */
    SITE_NAME("SITE_NAME"),
    /** 期间配置（导入时自动从该字段提取年月到period字段） */
    PERIOD("PERIOD");

    @EnumValue
    @JsonValue
    public final String name;

    FieldAttributeEnum(String name) {
        this.name = name;
    }
}
