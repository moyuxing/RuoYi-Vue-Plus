package org.dromara.base.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.dromara.base.domain.BaseCurrencyRate;
import org.dromara.base.domain.vo.BaseCurrencyRateVo;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

/**
 * 汇率Mapper接口
 *
 * @author Lion Li
 */
public interface BaseCurrencyRateMapper extends BaseMapperPlus<BaseCurrencyRate, BaseCurrencyRateVo> {

    /**
     * 分页查询汇率数据（含币种信息）
     */
    default Page<BaseCurrencyRateVo> selectPageRateList(Page<BaseCurrencyRate> page, Wrapper<BaseCurrencyRate> queryWrapper) {
        return this.selectVoPage(page, queryWrapper);
    }

}
