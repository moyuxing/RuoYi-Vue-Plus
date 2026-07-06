package org.dromara.base.service;

import org.dromara.base.domain.bo.BaseCurrencyBo;
import org.dromara.base.domain.vo.BaseCurrencyVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 币种Service接口
 *
 * @author Lion Li
 */
public interface IBaseCurrencyService {

    BaseCurrencyVo queryById(Long currencyId);

    PageResult<BaseCurrencyVo> queryPageList(BaseCurrencyBo bo, PageQuery pageQuery);

    List<BaseCurrencyVo> queryList(BaseCurrencyBo bo);

    Boolean insertByBo(BaseCurrencyBo bo);

    Boolean updateByBo(BaseCurrencyBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
