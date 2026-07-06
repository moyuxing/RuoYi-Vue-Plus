package org.dromara.dataCenter.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.enums.DataTypeEnum;
import org.dromara.dataCenter.domain.enums.FieldAttributeEnum;

import java.io.Serial;
import java.io.Serializable;

/**
 * 字段信息视图对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FieldInfo.class)
public class FieldInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "关联表ID")
    private Long tableId;

    @ExcelProperty(value = "字段名")
    private String fieldName;

    @ExcelProperty(value = "显示名")
    private String fieldDisplay;

    @ExcelProperty(value = "数据类型")
    private DataTypeEnum dataType;

    @ExcelProperty(value = "列索引")
    private Integer cellIndex;

    @ExcelProperty(value = "字段宽度")
    private Integer width;

    @ExcelProperty(value = "是否唯一键")
    private Boolean isUnique;

    @ExcelProperty(value = "列表展示")
    private Boolean isShow;

    @ExcelProperty(value = "是否非空")
    private Boolean isNotNull;

    @ExcelProperty(value = "字段属性")
    private FieldAttributeEnum fieldAttribute;

    @ExcelProperty(value = "系统标识")
    private Boolean sysIdentifier;

}
