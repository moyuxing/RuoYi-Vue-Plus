package org.dromara.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.BaseCurrency;
import org.dromara.base.domain.bo.BaseCurrencyBo;
import org.dromara.base.domain.vo.BaseCurrencyVo;
import org.dromara.base.mapper.BaseCurrencyMapper;
import org.dromara.base.service.IBaseCurrencyService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
@Service
public class BaseCurrencyServiceImpl implements IBaseCurrencyService {

    private final BaseCurrencyMapper baseCurrencyMapper;

    @Override
    public BaseCurrencyVo queryById(Long currencyId) {
        return baseCurrencyMapper.selectVoById(currencyId);
    }

    @Override
    public PageResult<BaseCurrencyVo> queryPageList(BaseCurrencyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BaseCurrency> lqw = buildQueryWrapper(bo);
        Page<BaseCurrencyVo> page = baseCurrencyMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<BaseCurrencyVo> queryList(BaseCurrencyBo bo) {
        return baseCurrencyMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<BaseCurrency> buildQueryWrapper(BaseCurrencyBo bo) {
        return Wrappers.<BaseCurrency>lambdaQuery()
            .eq(StringUtils.isNotBlank(bo.getCurrencyCode()), BaseCurrency::getCurrencyCode, bo.getCurrencyCode())
            .like(StringUtils.isNotBlank(bo.getCurrencyName()), BaseCurrency::getCurrencyName, bo.getCurrencyName())
            .eq(StringUtils.isNotBlank(bo.getBaseCurrency()), BaseCurrency::getBaseCurrency, bo.getBaseCurrency())
            .eq(StringUtils.isNotBlank(bo.getStatus()), BaseCurrency::getStatus, bo.getStatus())
            .orderByAsc(BaseCurrency::getOrderNum, BaseCurrency::getCurrencyId);
    }

    @Override
    public Boolean insertByBo(BaseCurrencyBo bo) {
        BaseCurrency add = MapstructUtils.convert(bo, BaseCurrency.class);
        boolean flag = baseCurrencyMapper.insert(add) > 0;
        if (flag) {
            bo.setCurrencyId(add.getCurrencyId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(BaseCurrencyBo bo) {
        BaseCurrency update = MapstructUtils.convert(bo, BaseCurrency.class);
        return baseCurrencyMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return baseCurrencyMapper.deleteByIds(ids) > 0;
    }

}
