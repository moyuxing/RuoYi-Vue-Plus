package org.dromara.dataCenter.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.dataCenter.domain.enums.DataTypeEnum;
import org.dromara.dataCenter.domain.enums.FieldAttributeEnum;

import java.io.Serial;

/**
 * 字段元数据对象 data_center_field_info
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_center_field_info")
public class FieldInfo extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 关联表ID
     */
    private Long tableId;

    /**
     * 数据库字段名
     */
    private String fieldName;

    /**
     * 显示名称
     */
    private String fieldDisplay;

    /**
     * 数据类型
     */
    private DataTypeEnum dataType;

    /**
     * Excel列索引（0开始）
     */
    private Integer cellIndex;

    /**
     * 字段宽度
     */
    private Integer width;

    /**
     * 是否参与唯一键去重
     */
    private Boolean isUnique;

    /**
     * 列表是否展示
     */
    private Boolean isShow;

    /**
     * 是否非空
     */
    private Boolean isNotNull;

    /**
     * 字段属性（NORMAL/SITE_NAME/PERIOD）
     */
    private FieldAttributeEnum fieldAttribute;

    /**
     * 是否系统字段
     */
    private Boolean sysIdentifier;

}
