package org.dromara.dataCenter.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.dataCenter.domain.TableLog;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 导入日志业务对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = TableLog.class, reverseConvertGenerate = false)
public class TableLogBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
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
     * 平台编码
     */
    private String platformCode;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 关联OSS文件
     */
    private Long ossId;

    /**
     * 数据来源
     */
    private String dataSource;

    /**
     * 导入条数
     */
    private Long dataSize;

    /**
     * 状态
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
     * 租户ID
     */
    private String tenantId;

    /**
     * 上传时间
     */
    private LocalDateTime uploadTime;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

    /**
     * 时间范围开始
     */
    private LocalDate beginDate;

    /**
     * 时间范围结束
     */
    private LocalDate endDate;

}
