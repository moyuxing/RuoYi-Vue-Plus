package org.dromara.report.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 数据源元数据对象 report_data_source
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Data
@TableName("report_data_source")
public class ReportDataSource implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 数据库表名
     */
    private String tableName;

    /**
     * 中文表名
     */
    private String tableAlias;

    /**
     * 数据库字段名
     */
    private String fieldName;

    /**
     * 中文字段名
     */
    private String fieldAlias;

    /**
     * 字段类型
     */
    private String fieldType;

    /**
     * 是否可作维度
     */
    private Boolean isDimension;

    /**
     * 是否可作指标
     */
    private Boolean isMetric;

    /**
     * 关联信息JSON
     */
    private String joinInfo;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
