package org.dromara.report.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.report.domain.ReportDefinition;

import java.io.Serial;
import java.io.Serializable;

/**
 * 报表定义业务对象
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = ReportDefinition.class, reverseConvertGenerate = false)
public class ReportDefinitionBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 报表名称
     */
    @NotBlank(message = "报表名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String name;

    /**
     * 报表描述
     */
    private String description;

    /**
     * 数据源类型
     */
    @NotBlank(message = "数据源类型不能为空", groups = {AddGroup.class})
    private String sourceType;

    /**
     * 查询SQL
     */
    @NotBlank(message = "查询SQL不能为空", groups = {AddGroup.class})
    private String querySql;

    /**
     * 渲染配置JSON
     */
    private String renderConfig;

    /**
     * 参数定义JSON
     */
    private String paramSchema;

    /**
     * 对话历史JSON
     */
    private String conversation;

    /**
     * 图表类型
     */
    private String chartType;

    /**
     * 状态
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
