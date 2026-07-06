package org.dromara.report.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 报表定义对象 report_definition
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("report_definition")
public class ReportDefinition extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 报表名称
     */
    private String name;

    /**
     * 报表描述
     */
    private String description;

    /**
     * 数据源类型（FINANCE/DATA_CENTER）
     */
    private String sourceType;

    /**
     * AI生成的查询SQL
     */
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
     * 图表类型（TABLE/BAR/LINE/PIE/MIXED）
     */
    private String chartType;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
