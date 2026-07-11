package org.dromara.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.BaseBankAccount;
import org.dromara.base.domain.bo.BaseBankAccountBo;
import org.dromara.base.domain.vo.BaseBankAccountVo;
import org.dromara.base.mapper.BaseBankAccountMapper;
import org.dromara.base.service.IBaseBankAccountService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
@Service
public class BaseBankAccountServiceImpl implements IBaseBankAccountService {

    private final BaseBankAccountMapper baseBankAccountMapper;

    @Override
    public BaseBankAccountVo queryById(Long accountId) {
        return baseBankAccountMapper.selectVoById(accountId);
    }

    @Override
    public PageResult<BaseBankAccountVo> queryPageList(BaseBankAccountBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BaseBankAccount> lqw = buildQueryWrapper(bo);
        Page<BaseBankAccountVo> page = baseBankAccountMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<BaseBankAccountVo> queryList(BaseBankAccountBo bo) {
        return baseBankAccountMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<BaseBankAccount> buildQueryWrapper(BaseBankAccountBo bo) {
        return Wrappers.<BaseBankAccount>lambdaQuery()
            .like(StringUtils.isNotBlank(bo.getAccountName()), BaseBankAccount::getAccountName, bo.getAccountName())
            .eq(StringUtils.isNotBlank(bo.getBankName()), BaseBankAccount::getBankName, bo.getBankName())
            .eq(StringUtils.isNotBlank(bo.getCurrencyCode()), BaseBankAccount::getCurrencyCode, bo.getCurrencyCode())
            .like(StringUtils.isNotBlank(bo.getHolderName()), BaseBankAccount::getHolderName, bo.getHolderName())
            .eq(StringUtils.isNotBlank(bo.getStatus()), BaseBankAccount::getStatus, bo.getStatus())
            .orderByAsc(BaseBankAccount::getOrderNum, BaseBankAccount::getAccountId);
    }

    @Override
    public Boolean insertByBo(BaseBankAccountBo bo) {
        BaseBankAccount add = MapstructUtils.convert(bo, BaseBankAccount.class);
        boolean flag = baseBankAccountMapper.insert(add) > 0;
        if (flag) {
            bo.setAccountId(add.getAccountId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(BaseBankAccountBo bo) {
        BaseBankAccount update = MapstructUtils.convert(bo, BaseBankAccount.class);
        return baseBankAccountMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return baseBankAccountMapper.deleteByIds(ids) > 0;
    }

}
