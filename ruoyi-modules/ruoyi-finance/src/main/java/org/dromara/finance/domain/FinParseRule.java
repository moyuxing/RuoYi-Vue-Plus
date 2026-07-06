package org.dromara.finance.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 费用解析规则对象 fin_parse_rule
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_parse_rule")
public class FinParseRule extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @TableId(value = "rule_id")
    private Long ruleId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 关联数据中心表（data_center_table_info.id）
     */
    private Long tableId;

    /**
     * 平台（字典 base_platform）
     */
    private String platform;

    /**
     * 自定义处理器Bean名称（配置型为空）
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

}
