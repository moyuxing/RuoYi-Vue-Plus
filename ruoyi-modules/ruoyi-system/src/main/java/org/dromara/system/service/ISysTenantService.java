package org.dromara.system.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.system.domain.bo.SysTenantBo;
import org.dromara.system.domain.vo.SysTenantCreateResultVo;
import org.dromara.system.domain.vo.SysTenantVo;

import java.util.Collection;
import java.util.List;

/**
 * 租户管理服务。
 *
 * @author codex
 */
public interface ISysTenantService {

    PageResult<SysTenantVo> queryPageList(SysTenantBo bo, PageQuery pageQuery);

    List<SysTenantVo> queryList(SysTenantBo bo);

    SysTenantVo queryById(Long tenantId);

    SysTenantCreateResultVo insertByBo(SysTenantBo bo);

    Boolean updateByBo(SysTenantBo bo);

    Boolean updateTenantStatus(Long tenantId, String status);

    Boolean deleteWithValidByIds(Collection<Long> tenantIds);

    Boolean refreshTenantRegistry();

    /**
     * Initialize a tenant database by tenant code.
     *
     * @param tenantCode tenant code
     * @return result
     */
    Boolean initializeTenantDatabase(String tenantCode);

    /**
     * Drop and initialize a tenant database by tenant code.
     *
     * @param tenantCode tenant code
     * @return result
     */
    Boolean reinitializeTenantDatabase(String tenantCode);

    Boolean checkTenantCodeUnique(SysTenantBo bo);

    Boolean checkDomainUnique(SysTenantBo bo);

}
