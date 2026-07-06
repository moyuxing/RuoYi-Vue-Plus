package org.dromara.finance.service;

import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.finance.domain.vo.FinParseRuleVo;

/**
 * 自定义解析处理器接口
 * <p>
 * 当配置型规则（condition_json + amount_expression）无法满足复杂业务逻辑时，
 * 实现此接口并通过 @Component 注册为 Spring Bean，在 fin_parse_rule.handler_bean
 * 中指定 Bean 名称即可接管解析逻辑。
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface IFinParseHandler {

    /**
     * 执行自定义解析
     *
     * @param rule      当前规则（含规则配置信息）
     * @param tableInfo 数据源表信息
     * @param period    可选年月，为空表示全量
     * @return 生成的财务明细条数
     */
    int handle(FinParseRuleVo rule, TableInfoVo tableInfo, String period);

}
