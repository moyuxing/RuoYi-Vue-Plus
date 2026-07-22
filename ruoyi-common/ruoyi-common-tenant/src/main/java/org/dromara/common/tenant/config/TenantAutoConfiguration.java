package org.dromara.common.tenant.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.hikaricp.HikariDataSourceCreator;
import jakarta.servlet.DispatcherType;
import org.dromara.common.tenant.filter.TenantResolveFilter;
import org.dromara.common.tenant.properties.TenantProperties;
import org.dromara.common.tenant.service.DefaultTenantSecretResolver;
import org.dromara.common.tenant.service.TenantMcpCredentialService;
import org.dromara.common.tenant.service.TenantDatabaseInitializer;
import org.dromara.common.tenant.service.TenantDataSourceLoader;
import org.dromara.common.tenant.service.TenantDataSourceManager;
import org.dromara.common.tenant.service.TenantSecretResolver;
import org.dromara.common.tenant.service.TenantRegistryService;
import org.dromara.common.tenant.service.TenantSnailAiAppService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 多租户自动配置。
 *
 * @author codex
 */
@AutoConfiguration
@EnableConfigurationProperties(TenantProperties.class)
public class TenantAutoConfiguration {

    @Bean
    public TenantRegistryService tenantRegistryService(JdbcTemplate jdbcTemplate) {
        return new TenantRegistryService(jdbcTemplate);
    }

    @Bean
    @ConditionalOnMissingBean
    public TenantSecretResolver tenantSecretResolver(TenantProperties tenantProperties) {
        return new DefaultTenantSecretResolver(tenantProperties);
    }

    @Bean
    public TenantMcpCredentialService tenantMcpCredentialService(JdbcTemplate jdbcTemplate,
                                                                 TenantSecretResolver tenantSecretResolver,
                                                                 TenantProperties tenantProperties) {
        return new TenantMcpCredentialService(jdbcTemplate, tenantSecretResolver, tenantProperties);
    }

    @Bean
    public TenantSnailAiAppService tenantSnailAiAppService(JdbcTemplate jdbcTemplate,
                                                           TenantSecretResolver tenantSecretResolver) {
        return new TenantSnailAiAppService(jdbcTemplate, tenantSecretResolver);
    }

    @Bean
    public TenantDataSourceManager tenantDataSourceManager(DynamicRoutingDataSource dynamicRoutingDataSource,
                                                           TenantSecretResolver tenantSecretResolver,
                                                           HikariDataSourceCreator hikariDataSourceCreator) {
        return new TenantDataSourceManager(dynamicRoutingDataSource, tenantSecretResolver, hikariDataSourceCreator);
    }

    @Bean
    public TenantDatabaseInitializer tenantDatabaseInitializer(TenantProperties tenantProperties,
                                                              TenantRegistryService tenantRegistryService,
                                                              TenantDataSourceManager tenantDataSourceManager,
                                                              TenantSecretResolver tenantSecretResolver,
                                                              DynamicRoutingDataSource dynamicRoutingDataSource,
                                                              ResourceLoader resourceLoader) {
        return new TenantDatabaseInitializer(
            tenantProperties,
            tenantRegistryService,
            tenantDataSourceManager,
            tenantSecretResolver,
            dynamicRoutingDataSource,
            resourceLoader
        );
    }

    @Bean
    @ConditionalOnProperty(prefix = "tenant", name = "enabled", havingValue = "true")
    public TenantDataSourceLoader tenantDataSourceLoader(TenantProperties tenantProperties,
                                                         TenantRegistryService tenantRegistryService,
                                                         TenantDataSourceManager tenantDataSourceManager) {
        return new TenantDataSourceLoader(tenantProperties, tenantRegistryService, tenantDataSourceManager);
    }

    @Bean
    @ConditionalOnProperty(prefix = "tenant", name = "enabled", havingValue = "true")
    public FilterRegistrationBean<TenantResolveFilter> tenantResolveFilterRegistration(TenantProperties tenantProperties,
                                                                                       TenantRegistryService tenantRegistryService,
                                                                                       TenantMcpCredentialService tenantMcpCredentialService) {
        FilterRegistrationBean<TenantResolveFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new TenantResolveFilter(tenantProperties, tenantRegistryService, tenantMcpCredentialService));
        registration.setName("tenantResolveFilter");
        registration.addUrlPatterns("/*");
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setOrder(FilterRegistrationBean.HIGHEST_PRECEDENCE + 2);
        return registration;
    }
}
