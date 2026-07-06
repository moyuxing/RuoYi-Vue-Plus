package org.dromara.dataCenter.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 数据中心导入日志对象 data_center_table_log
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_center_table_log")
public class TableLog extends BaseEntity {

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
     * 店铺ID
     */
    private Long siteId;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 关联OSS文件ID
     */
    private Long ossId;

    /**
     * Sheet索引
     */
    private Integer sheetIndex;

    /**
     * 导入数据条数
     */
    private Integer dataSize;

    /**
     * 状态（0失败/1成功）
     */
    private Integer status;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 上传时间
     */
    private LocalDateTime uploadTime;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

}
