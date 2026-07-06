package org.dromara.finance.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.finance.domain.FinParseRule;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 费用解析规则业务对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = FinParseRule.class, reverseConvertGenerate = false)
public class FinParseRuleBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @NotNull(message = "规则ID不能为空", groups = {EditGroup.class})
    private Long ruleId;

    /**
     * 规则名称
     */
    @NotBlank(message = "规则名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String ruleName;

    /**
     * 关联数据中心表
     */
    @NotNull(message = "数据源表不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long tableId;

    /**
     * 平台
     */
    @NotBlank(message = "平台不能为空", groups = {AddGroup.class, EditGroup.class})
    private String platform;

    /**
     * 自定义处理器Bean名称
     */
    private String handlerBean;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 备注
     */
    private String remark;

    /**
     * 规则明细列表
     */
    private List<FinParseRuleDetailBo> detailList;

}
