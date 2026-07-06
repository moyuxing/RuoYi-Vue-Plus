package org.dromara.dataCenter.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.dataCenter.domain.enums.DataProcessTypeEnum;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;

import java.io.Serial;

/**
 * 数据表元数据对象 data_center_table_info
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_center_table_info")
public class TableInfo extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 数据库表名
     */
    private String tableName;

    /**
     * 显示名称
     */
    private String tableDisplay;

    /**
     * 表唯一标识（路由用）
     */
    private String tableNumber;

    /**
     * 标题行号（默认1）
     */
    private Integer titleRowStart;

    /**
     * 数据起始行号（默认2）
     */
    private Integer dataRowStart;

    /**
     * Sheet索引（默认0，-1表示全部）
     */
    private Integer sheetIndex;

    /**
     * 去重策略
     */
    private DedupStrategyEnum dedupStrategy;

    /**
     * 数据处理方式（SKIP跳过重复/COVER覆盖重复）
     */
    private DataProcessTypeEnum dataProcessType;

    /**
     * 自定义数据处理器key（对应MyRowHandlerFactory中的switch case）
     */
    private String dataHandler;

    /**
     * 文件编码（UTF-8/GB2312，留空自动检测）
     */
    private String encoding;

    /**
     * 备注
     */
    private String remark;

}
