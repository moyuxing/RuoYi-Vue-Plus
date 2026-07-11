package org.dromara.finance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.finance.domain.FinParseRule;
import org.dromara.finance.domain.FinParseRuleDetail;
import org.dromara.finance.domain.bo.FinParseRuleBo;
import org.dromara.finance.domain.vo.FinParseRuleDetailVo;
import org.dromara.finance.domain.vo.FinParseRuleVo;
import org.dromara.finance.mapper.FinParseRuleDetailMapper;
import org.dromara.finance.mapper.FinParseRuleMapper;
import org.dromara.finance.service.IFinParseRuleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 费用解析规则Service实现
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class FinParseRuleServiceImpl implements IFinParseRuleService {

    private final FinParseRuleMapper ruleMapper;
    private final FinParseRuleDetailMapper detailMapper;

    @Override
    public FinParseRuleVo queryById(Long ruleId) {
        FinParseRuleVo vo = ruleMapper.selectVoById(ruleId);
        if (vo != null) {
            vo.setDetailList(queryDetailList(ruleId));
        }
        return vo;
    }

    @Override
    public List<FinParseRuleVo> queryList(FinParseRuleBo bo) {
        if (bo == null) {
            bo = new FinParseRuleBo();
        }
        List<FinParseRuleVo> list = ruleMapper.selectVoList(Wrappers.<FinParseRule>lambdaQuery()
            .like(StrUtil.isNotBlank(bo.getRuleName()), FinParseRule::getRuleName, bo.getRuleName())
            .eq(bo.getTableId() != null, FinParseRule::getTableId, bo.getTableId())
            .eq(StrUtil.isNotBlank(bo.getPlatform()), FinParseRule::getPlatform, bo.getPlatform())
            .eq(StrUtil.isNotBlank(bo.getStatus()), FinParseRule::getStatus, bo.getStatus())
            .orderByAsc(FinParseRule::getOrderNum, FinParseRule::getRuleId));
        for (FinParseRuleVo vo : list) {
            vo.setDetailList(queryDetailList(vo.getRuleId()));
        }
        return list;
    }

    private List<FinParseRuleDetailVo> queryDetailList(Long ruleId) {
        return detailMapper.selectVoList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FinParseRuleDetail>()
                .eq(FinParseRuleDetail::getRuleId, ruleId)
                .orderByAsc(FinParseRuleDetail::getOrderNum)
        );
    }

    @Override
    @Transactional
    public Boolean insertByBo(FinParseRuleBo bo) {
        FinParseRule rule = MapstructUtils.convert(bo, FinParseRule.class);
        ruleMapper.insert(rule);
        Long ruleId = rule.getRuleId();
        bo.setRuleId(ruleId);

        if (bo.getDetailList() != null) {
            for (FinParseRuleDetail detail : convertDetails(bo.getDetailList())) {
                detail.setRuleId(ruleId);
                detailMapper.insert(detail);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public Boolean updateByBo(FinParseRuleBo bo) {
        // 删除旧明细
        detailMapper.delete(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FinParseRuleDetail>()
                .eq(FinParseRuleDetail::getRuleId, bo.getRuleId())
        );

        // 更新规则
        FinParseRule rule = MapstructUtils.convert(bo, FinParseRule.class);
        ruleMapper.updateById(rule);

        // 重新插入明细
        if (bo.getDetailList() != null) {
            for (FinParseRuleDetail detail : convertDetails(bo.getDetailList())) {
                detail.setRuleId(bo.getRuleId());
                detailMapper.insert(detail);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public Boolean deleteByIds(List<Long> ruleIds) {
        for (Long ruleId : ruleIds) {
            detailMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FinParseRuleDetail>()
                    .eq(FinParseRuleDetail::getRuleId, ruleId)
            );
            ruleMapper.deleteById(ruleId);
        }
        return true;
    }

    private List<FinParseRuleDetail> convertDetails(List<org.dromara.finance.domain.bo.FinParseRuleDetailBo> boList) {
        return boList.stream()
            .map(b -> MapstructUtils.convert(b, FinParseRuleDetail.class))
            .collect(Collectors.toList());
    }
}
