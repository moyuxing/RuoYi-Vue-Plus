package org.dromara.base.service;

import org.dromara.base.domain.bo.BaseBankAccountBo;
import org.dromara.base.domain.vo.BaseBankAccountVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 银行账户Service接口
 *
 * @author Lion Li
 */
public interface IBaseBankAccountService {

    BaseBankAccountVo queryById(Long accountId);

    PageResult<BaseBankAccountVo> queryPageList(BaseBankAccountBo bo, PageQuery pageQuery);

    List<BaseBankAccountVo> queryList(BaseBankAccountBo bo);

    Boolean insertByBo(BaseBankAccountBo bo);

    Boolean updateByBo(BaseBankAccountBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
