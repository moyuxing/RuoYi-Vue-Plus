package org.dromara.report.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.report.domain.ReportDefinition;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 报表定义视图对象
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = ReportDefinition.class)
public class ReportDefinitionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String description;

    private String sourceType;

    private String querySql;

    private String renderConfig;

    private String paramSchema;

    private String conversation;

    private String chartType;

    private String status;

    private String remark;

    private Long createDept;

    private Long createBy;

    private LocalDateTime createTime;

    private Long updateBy;

    private LocalDateTime updateTime;

}
