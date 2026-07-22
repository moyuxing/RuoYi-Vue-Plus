package org.dromara.common.tenant.service;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.creator.hikaricp.HikariCpConfig;
import com.baomidou.dynamic.datasource.creator.hikaricp.HikariDataSourceCreator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.domain.TenantRegistry;

import javax.sql.DataSource;
import java.util.List;

/**
 * 租户动态数据源管理。
 *
 * @author codex
 */
@Slf4j
@RequiredArgsConstructor
public class TenantDataSourceManager {

    private final DynamicRoutingDataSource dynamicRoutingDataSource;

    private final TenantSecretResolver tenantSecretResolver;

    private final HikariDataSourceCreator hikariDataSourceCreator;

    public void registerTenants(List<TenantRegistry> tenants) {
        for (TenantRegistry tenant : tenants) {
            registerTenant(tenant);
        }
    }

    public void registerTenant(TenantRegistry tenant) {
        if (tenant == null || StringUtils.isBlank(tenant.getDsKey())) {
            return;
        }
        if (dynamicRoutingDataSource.getDataSources().containsKey(tenant.getDsKey())) {
            return;
        }
        DataSourceProperty property = buildDataSourceProperty(tenant);
        DataSource dataSource = hikariDataSourceCreator.createDataSource(property);
        dynamicRoutingDataSource.addDataSource(tenant.getDsKey(), dataSource);
        log.info("租户数据源注册成功 tenantCode={}, dsKey={}", tenant.getTenantCode(), tenant.getDsKey());
    }

    public void removeTenant(String dsKey) {
        if (StringUtils.isBlank(dsKey) || !dynamicRoutingDataSource.getDataSources().containsKey(dsKey)) {
            return;
        }
        dynamicRoutingDataSource.removeDataSource(dsKey);
        log.info("租户数据源移除成功 dsKey={}", dsKey);
    }

    private DataSourceProperty buildDataSourceProperty(TenantRegistry tenant) {
        DataSourceProperty property = new DataSourceProperty();
        property.setPoolName(tenant.getDsKey());
        property.setDriverClassName(tenant.getDriverClassName());
        property.setUrl(tenant.getJdbcUrl());
        property.setUsername(tenant.getUsername());
        property.setPassword(tenantSecretResolver.resolveDatasourcePassword(tenant.getTenantCode(), tenant.getPasswordCipher()));
        property.setLazy(Boolean.TRUE.equals(tenant.getLazy()));

        HikariCpConfig hikari = new HikariCpConfig();
        if (tenant.getPoolMinIdle() != null) {
            hikari.setMinimumIdle(tenant.getPoolMinIdle());
        }
        if (tenant.getPoolMaxSize() != null) {
            hikari.setMaximumPoolSize(tenant.getPoolMaxSize());
        }
        property.setHikari(hikari);
        return property;
    }
}
