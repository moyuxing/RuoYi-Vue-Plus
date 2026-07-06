package org.dromara.dataCenter.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 数据重复处理方式枚举
 *
 * @author ZDD
 * @date 2026-07-01
 */
public enum DataProcessTypeEnum {
    /** 跳过重复数据 */
    SKIP("SKIP"),
    /** 覆盖重复数据 */
    COVER("COVER");

    @EnumValue
    @JsonValue
    public final String name;

    DataProcessTypeEnum(String name) {
        this.name = name;
    }
}
