package org.dromara.finance.service;

/**
 * 费用解析执行器Service接口
 * 核心职责：将解析规则转换为SQL并执行
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface IFinParseExecutorService {

    /**
     * 按规则执行解析（全量：解析所有未解析过的数据）
     *
     * @param ruleId 规则ID
     * @return 解析生成的明细条数
     */
    int execute(Long ruleId);

    /**
     * 按规则+指定period执行解析
     *
     * @param ruleId 规则ID
     * @param period 年月（如 202506）
     * @return 解析生成的明细条数
     */
    int executeByPeriod(Long ruleId, String period);

}
