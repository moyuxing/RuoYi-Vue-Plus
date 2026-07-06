package org.dromara.report.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 数据源元数据视图对象
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Data
public class ReportDataSourceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String tableName;

    private String tableAlias;

    private String fieldName;

    private String fieldAlias;

    private String fieldType;

    private Boolean isDimension;

    private Boolean isMetric;

    private String joinInfo;

    private Integer sortOrder;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
