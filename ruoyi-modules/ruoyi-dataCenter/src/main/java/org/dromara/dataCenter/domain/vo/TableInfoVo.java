package org.dromara.dataCenter.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.dataCenter.domain.TableInfo;
import org.dromara.dataCenter.domain.enums.DataProcessTypeEnum;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据表视图对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = TableInfo.class)
public class TableInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "表名")
    private String tableName;

    @ExcelProperty(value = "显示名称")
    private String tableDisplay;

    @ExcelProperty(value = "表唯一标识")
    private String tableNumber;

    @ExcelProperty(value = "标题行号")
    private Integer titleRowStart;

    @ExcelProperty(value = "数据起始行号")
    private Integer dataRowStart;

    @ExcelProperty(value = "Sheet索引")
    private Integer sheetIndex;

    @ExcelProperty(value = "去重策略")
    private DedupStrategyEnum dedupStrategy;

    @ExcelProperty(value = "数据处理方式")
    private DataProcessTypeEnum dataProcessType;

    @ExcelProperty(value = "自定义处理器")
    private String dataHandler;

    @ExcelProperty(value = "文件编码")
    private String encoding;

    @ExcelProperty(value = "备注")
    private String remark;

    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 字段列表
     */
    private List<FieldInfoVo> fieldInfoList;

}
