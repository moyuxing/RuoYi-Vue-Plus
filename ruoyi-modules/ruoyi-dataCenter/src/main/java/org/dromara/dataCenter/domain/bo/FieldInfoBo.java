package org.dromara.dataCenter.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.enums.DataTypeEnum;
import org.dromara.dataCenter.domain.enums.FieldAttributeEnum;

import java.io.Serial;
import java.io.Serializable;

/**
 * 字段信息业务对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = FieldInfo.class, reverseConvertGenerate = false)
public class FieldInfoBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Long id;

    /**
     * 关联表ID
     */
    private Long tableId;

    /**
     * 字段名
     */
    private String fieldName;

    /**
     * 显示名
     */
    private String fieldDisplay;

    /**
     * 数据类型
     */
    private DataTypeEnum dataType;

    /**
     * Excel列索引
     */
    private Integer cellIndex;

    /**
     * 字段宽度
     */
    private Integer width;

    /**
     * 是否唯一键
     */
    private Boolean isUnique;

    /**
     * 列表展示
     */
    private Boolean isShow;

    /**
     * 是否非空
     */
    private Boolean isNotNull;

    /**
     * 字段属性
     */
    private FieldAttributeEnum fieldAttribute;

}
