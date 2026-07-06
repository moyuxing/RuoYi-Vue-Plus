package org.dromara.base.service;

import org.dromara.base.domain.bo.BaseCurrencyRateBo;
import org.dromara.base.domain.vo.BaseCurrencyRateVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 汇率Service接口
 *
 * @author Lion Li
 */
public interface IBaseCurrencyRateService {

    BaseCurrencyRateVo queryById(Long rateId);

    PageResult<BaseCurrencyRateVo> queryPageList(BaseCurrencyRateBo bo, PageQuery pageQuery);

    List<BaseCurrencyRateVo> queryList(BaseCurrencyRateBo bo);

    Boolean insertByBo(BaseCurrencyRateBo bo);

    Boolean updateByBo(BaseCurrencyRateBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
