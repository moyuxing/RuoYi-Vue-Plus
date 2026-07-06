package org.dromara.dataCenter.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * 动态表数据视图对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
public class TableDataVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 数据行（Map结构，key为字段名）
     */
    private Map<String, Object> data;

}
