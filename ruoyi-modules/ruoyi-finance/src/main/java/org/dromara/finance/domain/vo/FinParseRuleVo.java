package org.dromara.finance.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.finance.domain.FinParseRule;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 费用解析规则视图对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@AutoMapper(target = FinParseRule.class)
public class FinParseRuleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long ruleId;

    private String ruleName;

    private Long tableId;

    private String tableName;

    private String platform;

    private String handlerBean;

    private String status;

    private Integer orderNum;

    private String remark;

    private LocalDateTime createTime;

    /**
     * 规则明细列表
     */
    private List<FinParseRuleDetailVo> detailList;

}
