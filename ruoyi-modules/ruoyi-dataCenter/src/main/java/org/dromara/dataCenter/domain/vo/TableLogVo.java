package org.dromara.dataCenter.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.dataCenter.domain.TableLog;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 导入日志视图对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = TableLog.class)
public class TableLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "表ID")
    private Long tableId;

    @ExcelProperty(value = "店铺ID")
    private Long siteId;

    @ExcelProperty(value = "文件名")
    private String fileName;

    @ExcelProperty(value = "关联OSS")
    private Long ossId;

    @ExcelProperty(value = "导入条数")
    private Integer dataSize;

    @ExcelProperty(value = "状态")
    private Integer status;

    @ExcelProperty(value = "错误信息")
    private String errorMsg;

    @ExcelProperty(value = "批次号")
    private String batchNo;

    @ExcelProperty(value = "上传时间")
    private LocalDateTime uploadTime;

    @ExcelProperty(value = "完成时间")
    private LocalDateTime finishTime;

}
