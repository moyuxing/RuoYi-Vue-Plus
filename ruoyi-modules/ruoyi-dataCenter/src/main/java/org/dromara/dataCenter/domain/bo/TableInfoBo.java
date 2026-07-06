package org.dromara.dataCenter.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.TableInfo;
import org.dromara.dataCenter.domain.enums.DataProcessTypeEnum;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据表业务对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = TableInfo.class, reverseConvertGenerate = false)
public class TableInfoBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 数据库表名
     */
    @NotBlank(message = "表名不能为空", groups = {AddGroup.class})
    private String tableName;

    /**
     * 显示名称
     */
    private String tableDisplay;

    /**
     * 表唯一标识
     */
    private String tableNumber;

    /**
     * 标题行号
     */
    private Integer titleRowStart;

    /**
     * 数据起始行号
     */
    private Integer dataRowStart;

    /**
     * Sheet索引
     */
    private Integer sheetIndex;

    /**
     * 去重策略
     */
    private DedupStrategyEnum dedupStrategy;

    /**
     * 数据处理方式（SKIP/COVER）
     */
    private DataProcessTypeEnum dataProcessType;

    /**
     * 自定义数据处理器
     */
    private String dataHandler;

    /**
     * 文件编码
     */
    private String encoding;

    /**
     * 备注
     */
    private String remark;

    /**
     * 字段列表（建表/修改时使用）
     */
    private List<FieldInfo> fieldInfoList;

    /**
     * 扩展参数
     */
    private Map<String, Object> params = new HashMap<>();

}
