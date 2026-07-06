package org.dromara.finance.service;

import org.dromara.finance.domain.bo.FinParseRuleBo;
import org.dromara.finance.domain.vo.FinParseRuleVo;

import java.util.List;

/**
 * 费用解析规则Service接口
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface IFinParseRuleService {

    /**
     * 查询规则详情（含明细列表）
     */
    FinParseRuleVo queryById(Long ruleId);

    /**
     * 查询规则列表
     */
    List<FinParseRuleVo> queryList(FinParseRuleBo bo);

    /**
     * 新增规则（含明细）
     */
    Boolean insertByBo(FinParseRuleBo bo);

    /**
     * 修改规则（含明细：先删后增）
     */
    Boolean updateByBo(FinParseRuleBo bo);

    /**
     * 删除规则
     */
    Boolean deleteByIds(List<Long> ruleIds);

}
