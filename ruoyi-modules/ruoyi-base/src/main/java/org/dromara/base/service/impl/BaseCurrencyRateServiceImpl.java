package org.dromara.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.BaseCurrency;
import org.dromara.base.domain.BaseCurrencyRate;
import org.dromara.base.domain.bo.BaseCurrencyRateBo;
import org.dromara.base.domain.vo.BaseCurrencyRateVo;
import org.dromara.base.mapper.BaseCurrencyMapper;
import org.dromara.base.mapper.BaseCurrencyRateMapper;
import org.dromara.base.service.IBaseCurrencyRateService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
@Service
public class BaseCurrencyRateServiceImpl implements IBaseCurrencyRateService {

    private final BaseCurrencyRateMapper baseCurrencyRateMapper;
    private final BaseCurrencyMapper baseCurrencyMapper;

    @Override
    public BaseCurrencyRateVo queryById(Long rateId) {
        return baseCurrencyRateMapper.selectVoById(rateId);
    }

    @Override
    public PageResult<BaseCurrencyRateVo> queryPageList(BaseCurrencyRateBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BaseCurrencyRate> lqw = buildQueryWrapper(bo);
        Page<BaseCurrencyRateVo> page = baseCurrencyRateMapper.selectVoPage(pageQuery.build(), lqw);
        fillCurrencyInfo(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<BaseCurrencyRateVo> queryList(BaseCurrencyRateBo bo) {
        List<BaseCurrencyRateVo> list = baseCurrencyRateMapper.selectVoList(buildQueryWrapper(bo));
        fillCurrencyInfo(list);
        return list;
    }

    private LambdaQueryWrapper<BaseCurrencyRate> buildQueryWrapper(BaseCurrencyRateBo bo) {
        return Wrappers.<BaseCurrencyRate>lambdaQuery()
            .eq(bo.getCurrencyId() != null, BaseCurrencyRate::getCurrencyId, bo.getCurrencyId())
            .eq(StringUtils.isNotBlank(bo.getRateSource()), BaseCurrencyRate::getRateSource, bo.getRateSource())
            .eq(StringUtils.isNotBlank(bo.getStatus()), BaseCurrencyRate::getStatus, bo.getStatus())
            .orderByDesc(BaseCurrencyRate::getEffectiveStartDate, BaseCurrencyRate::getRateId);
    }

    @Override
    public Boolean insertByBo(BaseCurrencyRateBo bo) {
        BaseCurrencyRate add = MapstructUtils.convert(bo, BaseCurrencyRate.class);
        boolean flag = baseCurrencyRateMapper.insert(add) > 0;
        if (flag) {
            bo.setRateId(add.getRateId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(BaseCurrencyRateBo bo) {
        BaseCurrencyRate update = MapstructUtils.convert(bo, BaseCurrencyRate.class);
        return baseCurrencyRateMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return baseCurrencyRateMapper.deleteByIds(ids) > 0;
    }

    private void fillCurrencyInfo(List<BaseCurrencyRateVo> records) {
        for (BaseCurrencyRateVo vo : records) {
            if (vo.getCurrencyId() != null) {
                BaseCurrency currency = baseCurrencyMapper.selectById(vo.getCurrencyId());
                if (currency != null) {
                    vo.setCurrencyCode(currency.getCurrencyCode());
                    vo.setCurrencyName(currency.getCurrencyName());
                }
            }
        }
    }

}
