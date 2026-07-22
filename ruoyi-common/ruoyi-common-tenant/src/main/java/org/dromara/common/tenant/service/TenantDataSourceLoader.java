package org.dromara.common.tenant.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.tenant.domain.TenantRegistry;
import org.dromara.common.tenant.properties.TenantProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import java.util.List;

/**
 * 应用启动后加载租户数据源。
 *
 * @author codex
 */
@Slf4j
@RequiredArgsConstructor
public class TenantDataSourceLoader implements ApplicationRunner {

    private final TenantProperties tenantProperties;

    private final TenantRegistryService tenantRegistryService;

    private final TenantDataSourceManager tenantDataSourceManager;

    @Override
    public void run(ApplicationArguments args) {
        if (!tenantProperties.isEnabled() || !tenantProperties.isLoadOnStartup()) {
            return;
        }
        List<TenantRegistry> tenants = tenantRegistryService.loadEnabledTenants();
        tenantDataSourceManager.registerTenants(tenants);
        log.info("租户数据源启动加载完成 count={}", tenants.size());
    }
}
