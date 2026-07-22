package org.dromara.dataCenter.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 去重策略枚举
 *
 * @author ZDD
 * @date 2026-07-01
 */
public enum DedupStrategyEnum {
    /** 不去重，直接插入 */
    NONE("NONE"),
    /** 按时间范围先删除再导入 */
    TIME_RANGE("TIME_RANGE"),
    /** 联合唯一键去重（INSERT IGNORE / ON DUPLICATE KEY UPDATE） */
    UNIQUE_KEY("UNIQUE_KEY");

    @EnumValue
    @JsonValue
    public final String name;

    DedupStrategyEnum(String name) {
        this.name = name;
    }
}
