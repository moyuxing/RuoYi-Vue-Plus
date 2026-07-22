package org.dromara.system.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.tenant.constant.TenantConstants;
import org.dromara.common.tenant.domain.TenantRegistry;
import org.dromara.common.tenant.properties.TenantProperties;
import org.dromara.common.tenant.service.TenantDatabaseInitializer;
import org.dromara.common.tenant.service.TenantDataSourceManager;
import org.dromara.common.tenant.service.TenantRegistryService;
import org.dromara.common.tenant.service.TenantSecretResolver;
import org.dromara.system.domain.SysTenant;
import org.dromara.system.domain.SysTenantDatasource;
import org.dromara.system.domain.SysTenantMcpCredential;
import org.dromara.system.domain.SysTenantSnailAiApp;
import org.dromara.system.domain.bo.SysTenantBo;
import org.dromara.system.domain.bo.SysTenantDatasourceBo;
import org.dromara.system.domain.bo.SysTenantMcpCredentialBo;
import org.dromara.system.domain.bo.SysTenantSnailAiAppBo;
import org.dromara.system.domain.vo.SysTenantCreateResultVo;
import org.dromara.system.domain.vo.SysTenantDatasourceVo;
import org.dromara.system.domain.vo.SysTenantMcpCredentialVo;
import org.dromara.system.domain.vo.SysTenantSnailAiAppVo;
import org.dromara.system.domain.vo.SysTenantVo;
import org.dromara.system.mapper.SysTenantDatasourceMapper;
import org.dromara.system.mapper.SysTenantMcpCredentialMapper;
import org.dromara.system.mapper.SysTenantMapper;
import org.dromara.system.mapper.SysTenantSnailAiAppMapper;
import org.dromara.system.service.ISysTenantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * 租户管理服务实现。
 *
 * @author codex
 */
@RequiredArgsConstructor
@Service
@DS(TenantConstants.MASTER_DS_KEY)
public class SysTenantServiceImpl implements ISysTenantService {

    private static final String STATUS_INITING = "INITING";

    private static final String STATUS_ENABLED = "ENABLED";

    private static final String DEFAULT_DB_TYPE = "postgresql";

    private static final String DEFAULT_POSTGRES_DRIVER = "org.postgresql.Driver";

    private static final String DEFAULT_MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final SysTenantMapper tenantMapper;

    private final SysTenantDatasourceMapper datasourceMapper;

    private final SysTenantSnailAiAppMapper snailAiAppMapper;

    private final SysTenantMcpCredentialMapper mcpCredentialMapper;

    private final TenantProperties tenantProperties;

    private final TenantRegistryService tenantRegistryService;

    private final TenantDataSourceManager tenantDataSourceManager;

    private final TenantDatabaseInitializer tenantDatabaseInitializer;

    private final TenantSecretResolver tenantSecretResolver;

    @Override
    public PageResult<SysTenantVo> queryPageList(SysTenantBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<SysTenant> lqw = buildQueryWrapper(bo);
        Page<SysTenantVo> result = tenantMapper.selectVoPage(pageQuery.build(), lqw);
        result.getRecords().forEach(this::fillTenantDetail);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<SysTenantVo> queryList(SysTenantBo bo) {
        List<SysTenantVo> list = tenantMapper.selectVoList(buildQueryWrapper(bo));
        list.forEach(this::fillTenantDetail);
        return list;
    }

    @Override
    public SysTenantVo queryById(Long tenantId) {
        SysTenantVo tenant = tenantMapper.selectVoById(tenantId);
        fillTenantDetail(tenant);
        return tenant;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysTenantCreateResultVo insertByBo(SysTenantBo bo) {
        normalizeTenantBo(bo);
        if (!checkTenantCodeUnique(bo)) {
            throw new ServiceException("租户编码已存在: " + bo.getTenantCode());
        }
        if (!checkDomainUnique(bo)) {
            throw new ServiceException("租户域名已存在: " + bo.getDomain());
        }
        SysTenant tenant = MapstructUtils.convert(bo, SysTenant.class);
        tenant.setStatus(StringUtils.blankToDefault(tenant.getStatus(), STATUS_ENABLED));
        if (tenantMapper.insert(tenant) <= 0) {
            throw new ServiceException("Tenant creation failed");
        }
        bo.setTenantId(tenant.getTenantId());
        SysTenantDatasource datasource = buildDatasource(bo);
        datasourceMapper.insert(datasource);
        SysTenantSnailAiApp snailAiApp = shouldCreateSnailAiApp(bo) ? buildSnailAiApp(bo) : null;
        if (snailAiApp != null) {
            snailAiAppMapper.insert(snailAiApp);
        }
        McpCredentialBuildResult mcpCredentialResult = buildMcpCredential(bo, snailAiApp);
        if (mcpCredentialResult.credential() != null) {
            mcpCredentialMapper.insert(mcpCredentialResult.credential());
        }
        initializeTenantDatabaseOnCreate(tenant.getTenantCode());
        refreshTenantRuntime(tenant.getTenantCode());
        return buildCreateResult(tenant, datasource, snailAiApp, mcpCredentialResult);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(SysTenantBo bo) {
        normalizeTenantBo(bo);
        if (!checkTenantCodeUnique(bo)) {
            throw new ServiceException("租户编码已存在: " + bo.getTenantCode());
        }
        if (!checkDomainUnique(bo)) {
            throw new ServiceException("租户域名已存在: " + bo.getDomain());
        }
        SysTenant update = MapstructUtils.convert(bo, SysTenant.class);
        boolean flag = tenantMapper.updateById(update) > 0;
        if (bo.getDatasource() != null) {
            upsertDatasource(bo);
        }
        if (bo.getSnailAiApp() != null) {
            upsertSnailAiApp(bo);
        }
        if (bo.getMcpCredential() != null) {
            upsertMcpCredential(bo);
        }
        refreshTenantRuntime(bo.getTenantCode());
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateTenantStatus(Long tenantId, String status) {
        SysTenant tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            throw new ServiceException("租户不存在: " + tenantId);
        }
        SysTenantDatasource datasource = datasourceMapper.lambda()
            .eq(SysTenantDatasource::getTenantId, tenantId)
            .one(false);
        boolean flag = tenantMapper.lambda()
            .set(SysTenant::getStatus, status)
            .eq(SysTenant::getTenantId, tenantId)
            .update();
        refreshTenantRegistry();
        if (flag && StringUtils.equals(status, STATUS_ENABLED)) {
            refreshTenantRuntime(tenant.getTenantCode());
        } else if (flag && datasource != null) {
            tenantDataSourceManager.removeTenant(datasource.getDsKey());
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(Collection<Long> tenantIds) {
        if (tenantIds == null || tenantIds.isEmpty()) {
            return false;
        }
        List<String> dsKeys = datasourceMapper.selectList(QueryBuilder.lambda(SysTenantDatasource.class)
                .in(SysTenantDatasource::getTenantId, tenantIds)
                .build())
            .stream()
            .map(SysTenantDatasource::getDsKey)
            .toList();
        snailAiAppMapper.delete(QueryBuilder.lambda(SysTenantSnailAiApp.class)
            .in(SysTenantSnailAiApp::getTenantId, tenantIds)
            .build());
        mcpCredentialMapper.delete(QueryBuilder.lambda(SysTenantMcpCredential.class)
            .in(SysTenantMcpCredential::getTenantId, tenantIds)
            .build());
        datasourceMapper.delete(QueryBuilder.lambda(SysTenantDatasource.class)
            .in(SysTenantDatasource::getTenantId, tenantIds)
            .build());
        boolean flag = tenantMapper.deleteByIds(tenantIds) > 0;
        refreshTenantRegistry();
        dsKeys.forEach(tenantDataSourceManager::removeTenant);
        return flag;
    }

    @Override
    public Boolean refreshTenantRegistry() {
        List<TenantRegistry> tenants = tenantRegistryService.loadEnabledTenants();
        tenantDataSourceManager.registerTenants(tenants);
        return true;
    }

    @Override
    public Boolean initializeTenantDatabase(String tenantCode) {
        tenantDatabaseInitializer.initialize(tenantCode);
        return true;
    }

    @Override
    public Boolean reinitializeTenantDatabase(String tenantCode) {
        tenantDatabaseInitializer.reinitialize(tenantCode);
        return true;
    }

    @Override
    public Boolean checkTenantCodeUnique(SysTenantBo bo) {
        boolean exist = tenantMapper.lambda()
            .eq(SysTenant::getTenantCode, bo.getTenantCode())
            .neIfPresent(SysTenant::getTenantId, bo.getTenantId())
            .exists();
        return !exist;
    }

    @Override
    public Boolean checkDomainUnique(SysTenantBo bo) {
        boolean exist = tenantMapper.lambda()
            .eq(SysTenant::getDomain, normalizeDomain(bo.getDomain()))
            .neIfPresent(SysTenant::getTenantId, bo.getTenantId())
            .exists();
        return !exist;
    }

    private LambdaQueryWrapper<SysTenant> buildQueryWrapper(SysTenantBo bo) {
        return QueryBuilder.lambda(SysTenant.class)
            .eqIfPresent(SysTenant::getTenantId, bo.getTenantId())
            .eqIfText(SysTenant::getTenantCode, bo.getTenantCode())
            .likeIfText(SysTenant::getTenantName, bo.getTenantName())
            .eqIfText(SysTenant::getDomain, normalizeDomain(bo.getDomain()))
            .eqIfText(SysTenant::getStatus, bo.getStatus())
            .orderByDesc(SysTenant::getCreateTime)
            .build();
    }

    private void fillTenantDetail(SysTenantVo tenant) {
        if (tenant == null || tenant.getTenantId() == null) {
            return;
        }
        SysTenantDatasourceVo datasource = datasourceMapper.lambda()
            .eq(SysTenantDatasource::getTenantId, tenant.getTenantId())
            .voOne();
        SysTenantSnailAiAppVo snailAiApp = snailAiAppMapper.lambda()
            .eq(SysTenantSnailAiApp::getTenantId, tenant.getTenantId())
            .voOne();
        SysTenantMcpCredentialVo mcpCredential = mcpCredentialMapper.lambda()
            .eq(SysTenantMcpCredential::getTenantId, tenant.getTenantId())
            .voOne();
        tenant.setDatasource(datasource);
        tenant.setSnailAiApp(snailAiApp);
        tenant.setMcpCredential(mcpCredential);
    }

    private void normalizeTenantBo(SysTenantBo bo) {
        bo.setTenantCode(normalizeTenantCode(bo.getTenantCode()));
        bo.setDomain(normalizeDomain(StringUtils.blankToDefault(bo.getDomain(), buildDefaultDomain(bo.getTenantCode()))));
        if (StringUtils.isBlank(bo.getDomain())) {
            throw new ServiceException("租户域名不能为空，请填写域名或配置 tenant.default-domain-suffix");
        }
        bo.setStatus(StringUtils.blankToDefault(bo.getStatus(), STATUS_ENABLED));
    }

    private SysTenantDatasource buildDatasource(SysTenantBo bo) {
        SysTenantDatasourceBo datasourceBo = bo.getDatasource();
        if (datasourceBo == null) {
            datasourceBo = new SysTenantDatasourceBo();
            bo.setDatasource(datasourceBo);
        }
        TenantProperties.DefaultDatasource defaults = tenantProperties.getDefaultDatasource();
        datasourceBo.setTenantId(bo.getTenantId());
        datasourceBo.setTenantCode(bo.getTenantCode());
        datasourceBo.setDsKey(StringUtils.blankToDefault(datasourceBo.getDsKey(),
            applyTenantPlaceholders(StringUtils.blankToDefault(defaults.getDsKeyTemplate(), "tenant_{tenantCode}"), bo.getTenantCode())));
        datasourceBo.setDbType(StringUtils.blankToDefault(datasourceBo.getDbType(), StringUtils.blankToDefault(defaults.getDbType(), DEFAULT_DB_TYPE)));
        datasourceBo.setDriverClassName(StringUtils.blankToDefault(datasourceBo.getDriverClassName(),
            StringUtils.blankToDefault(defaults.getDriverClassName(), defaultDriverClassName(datasourceBo.getDbType()))));
        datasourceBo.setJdbcUrl(StringUtils.blankToDefault(datasourceBo.getJdbcUrl(),
            applyTenantPlaceholders(defaults.getJdbcUrlTemplate(), bo.getTenantCode())));
        datasourceBo.setUsername(StringUtils.blankToDefault(datasourceBo.getUsername(),
            applyTenantPlaceholders(defaults.getUsername(), bo.getTenantCode())));
        datasourceBo.setPasswordCipher(StringUtils.blankToDefault(datasourceBo.getPasswordCipher(),
            applyTenantPlaceholders(defaults.getPasswordCipher(), bo.getTenantCode())));
        datasourceBo.setPoolMaxSize(datasourceBo.getPoolMaxSize() == null ? defaults.getPoolMaxSize() : datasourceBo.getPoolMaxSize());
        datasourceBo.setPoolMinIdle(datasourceBo.getPoolMinIdle() == null ? defaults.getPoolMinIdle() : datasourceBo.getPoolMinIdle());
        datasourceBo.setLazy(datasourceBo.getLazy() == null ? defaults.getLazy() : datasourceBo.getLazy());
        datasourceBo.setStatus(StringUtils.blankToDefault(datasourceBo.getStatus(), StringUtils.blankToDefault(defaults.getStatus(), STATUS_ENABLED)));
        validateDatasource(datasourceBo);
        return MapstructUtils.convert(datasourceBo, SysTenantDatasource.class);
    }

    private void upsertDatasource(SysTenantBo bo) {
        SysTenantDatasource datasource = buildDatasource(bo);
        SysTenantDatasource exists = datasourceMapper.lambda()
            .eq(SysTenantDatasource::getTenantId, bo.getTenantId())
            .one();
        if (exists == null) {
            datasourceMapper.insert(datasource);
            return;
        }
        datasource.setId(exists.getId());
        datasourceMapper.updateById(datasource);
    }

    private SysTenantSnailAiApp buildSnailAiApp(SysTenantBo bo) {
        SysTenantSnailAiAppBo appBo = bo.getSnailAiApp();
        if (appBo == null) {
            appBo = new SysTenantSnailAiAppBo();
        }
        appBo.setTenantId(bo.getTenantId());
        appBo.setTenantCode(bo.getTenantCode());
        appBo.setServerBaseUrl(StringUtils.blankToDefault(appBo.getServerBaseUrl(), tenantProperties.getDefaultSnailAiServerBaseUrl()));
        appBo.setGrpcHost(StringUtils.blankToDefault(appBo.getGrpcHost(), tenantProperties.getDefaultSnailAiGrpcHost()));
        appBo.setGrpcPort(appBo.getGrpcPort() == null ? tenantProperties.getDefaultSnailAiGrpcPort() : appBo.getGrpcPort());
        appBo.setOpenapiBaseUrl(StringUtils.blankToDefault(appBo.getOpenapiBaseUrl(), tenantProperties.getDefaultSnailAiOpenapiBaseUrl()));
        appBo.setTemplateAppId(StringUtils.blankToDefault(appBo.getTemplateAppId(), tenantProperties.getDefaultSnailAiTemplateAppId()));
        appBo.setAppId(StringUtils.blankToDefault(appBo.getAppId(), "tenant-" + bo.getTenantCode()));
        String defaultAppToken = StringUtils.blankToDefault(tenantProperties.getDefaultSnailAiAppToken(), generateSecret("SAI_"));
        appBo.setAppTokenCipher(StringUtils.blankToDefault(appBo.getAppTokenCipher(),
            tenantSecretResolver.protectSecret(bo.getTenantCode(), defaultAppToken)));
        appBo.setStatus(StringUtils.blankToDefault(appBo.getStatus(), STATUS_ENABLED));
        if (StringUtils.isBlank(appBo.getAppId())) {
            return null;
        }
        return MapstructUtils.convert(appBo, SysTenantSnailAiApp.class);
    }

    private void upsertSnailAiApp(SysTenantBo bo) {
        SysTenantSnailAiApp snailAiApp = buildSnailAiApp(bo);
        if (snailAiApp == null) {
            return;
        }
        SysTenantSnailAiApp exists = snailAiAppMapper.lambda()
            .eq(SysTenantSnailAiApp::getTenantId, bo.getTenantId())
            .one();
        if (exists == null) {
            snailAiAppMapper.insert(snailAiApp);
            return;
        }
        snailAiApp.setId(exists.getId());
        snailAiAppMapper.updateById(snailAiApp);
    }

    private McpCredentialBuildResult buildMcpCredential(SysTenantBo bo, SysTenantSnailAiApp snailAiApp) {
        if (!shouldCreateMcpCredential(bo, snailAiApp)) {
            return new McpCredentialBuildResult(null, null);
        }
        SysTenantMcpCredentialBo credentialBo = bo.getMcpCredential();
        if (credentialBo == null) {
            credentialBo = new SysTenantMcpCredentialBo();
        }
        String snailAiAppId = resolveSnailAiAppId(bo, snailAiApp);
        if (StringUtils.isBlank(snailAiAppId)) {
            return new McpCredentialBuildResult(null, null);
        }
        credentialBo.setTenantId(bo.getTenantId());
        credentialBo.setTenantCode(bo.getTenantCode());
        credentialBo.setSnailAiAppId(StringUtils.blankToDefault(credentialBo.getSnailAiAppId(), snailAiAppId));
        credentialBo.setMcpClientId(StringUtils.blankToDefault(credentialBo.getMcpClientId(), "mcp-" + bo.getTenantCode()));
        String plainSecret = null;
        if (StringUtils.isBlank(credentialBo.getSecretCipher())) {
            plainSecret = generateSecret("MCP_");
            credentialBo.setSecretCipher(tenantSecretResolver.protectSecret(bo.getTenantCode(), plainSecret));
        }
        credentialBo.setStatus(StringUtils.blankToDefault(credentialBo.getStatus(), STATUS_ENABLED));
        return new McpCredentialBuildResult(MapstructUtils.convert(credentialBo, SysTenantMcpCredential.class), plainSecret);
    }

    private void upsertMcpCredential(SysTenantBo bo) {
        SysTenantSnailAiApp snailAiApp = snailAiAppMapper.lambda()
            .eq(SysTenantSnailAiApp::getTenantId, bo.getTenantId())
            .one(false);
        McpCredentialBuildResult credentialResult = buildMcpCredential(bo, snailAiApp);
        SysTenantMcpCredential credential = credentialResult.credential();
        if (credential == null) {
            return;
        }
        SysTenantMcpCredential exists = mcpCredentialMapper.lambda()
            .eq(SysTenantMcpCredential::getTenantId, bo.getTenantId())
            .one(false);
        if (exists == null) {
            mcpCredentialMapper.insert(credential);
            return;
        }
        credential.setId(exists.getId());
        mcpCredentialMapper.updateById(credential);
    }

    private String resolveSnailAiAppId(SysTenantBo bo, SysTenantSnailAiApp snailAiApp) {
        if (snailAiApp != null && StringUtils.isNotBlank(snailAiApp.getAppId())) {
            return snailAiApp.getAppId();
        }
        if (bo.getSnailAiApp() != null && StringUtils.isNotBlank(bo.getSnailAiApp().getAppId())) {
            return bo.getSnailAiApp().getAppId();
        }
        return "tenant-" + bo.getTenantCode();
    }

    private boolean shouldCreateSnailAiApp(SysTenantBo bo) {
        if (bo.getAutoCreateSnailAiApp() == null) {
            return tenantProperties.isAutoCreateSnailAiApp();
        }
        if (Boolean.TRUE.equals(bo.getAutoCreateSnailAiApp())) {
            return true;
        }
        return bo.getSnailAiApp() != null && StringUtils.isNotBlank(bo.getSnailAiApp().getAppId());
    }

    private boolean shouldCreateMcpCredential(SysTenantBo bo, SysTenantSnailAiApp snailAiApp) {
        if (snailAiApp == null && (bo.getMcpCredential() == null || StringUtils.isBlank(bo.getMcpCredential().getSnailAiAppId()))) {
            return false;
        }
        if (bo.getAutoCreateMcpCredential() == null) {
            return tenantProperties.isAutoCreateMcpCredential();
        }
        return Boolean.TRUE.equals(bo.getAutoCreateMcpCredential()) || bo.getMcpCredential() != null;
    }

    private String buildDefaultDomain(String tenantCode) {
        if (StringUtils.isAnyBlank(tenantCode, tenantProperties.getDefaultDomainSuffix())) {
            return null;
        }
        return tenantCode + "." + tenantProperties.getDefaultDomainSuffix();
    }

    private String defaultDriverClassName(String dbType) {
        if (StringUtils.equalsIgnoreCase(dbType, "mysql")) {
            return DEFAULT_MYSQL_DRIVER;
        }
        return DEFAULT_POSTGRES_DRIVER;
    }

    private String applyTenantPlaceholders(String value, String tenantCode) {
        if (StringUtils.isBlank(value)) {
            return value;
        }
        String normalizedTenantCode = StringUtils.trimToEmpty(tenantCode);
        return value
            .replace("{tenantCode}", normalizedTenantCode)
            .replace("{tenantCodeLower}", normalizedTenantCode.toLowerCase(Locale.ROOT));
    }

    private void validateDatasource(SysTenantDatasourceBo datasourceBo) {
        if (StringUtils.isBlank(datasourceBo.getDriverClassName())) {
            throw new ServiceException("租户数据源驱动类名不能为空，请填写数据源或配置 tenant.default-datasource.driver-class-name");
        }
        if (StringUtils.isBlank(datasourceBo.getJdbcUrl())) {
            throw new ServiceException("租户数据源 JDBC 地址不能为空，请填写数据源或配置 tenant.default-datasource.jdbc-url-template");
        }
        if (StringUtils.isBlank(datasourceBo.getUsername())) {
            throw new ServiceException("租户数据源用户名不能为空，请填写数据源或配置 tenant.default-datasource.username");
        }
        if (StringUtils.isBlank(datasourceBo.getPasswordCipher())) {
            throw new ServiceException("租户数据源密码不能为空，请填写数据源或配置 tenant.default-datasource.password-cipher");
        }
        if (datasourceBo.getPoolMaxSize() == null || datasourceBo.getPoolMaxSize() < 1) {
            datasourceBo.setPoolMaxSize(5);
        }
        if (datasourceBo.getPoolMinIdle() == null || datasourceBo.getPoolMinIdle() < 0) {
            datasourceBo.setPoolMinIdle(0);
        }
        if (datasourceBo.getLazy() == null) {
            datasourceBo.setLazy(Boolean.TRUE);
        }
    }

    private void initializeTenantDatabaseOnCreate(String tenantCode) {
        if (!tenantProperties.getDatabaseInitializer().isEnabled()
            || !tenantProperties.getDatabaseInitializer().isInitializeOnCreate()) {
            return;
        }
        tenantDatabaseInitializer.initialize(tenantCode);
    }

    private void refreshTenantRuntime(String tenantCode) {
        refreshTenantRegistry();
        TenantRegistry tenant = tenantRegistryService.getRegistryByTenantCode(tenantCode);
        if (tenant != null) {
            tenantDataSourceManager.registerTenant(tenant);
        }
    }

    private String normalizeTenantCode(String tenantCode) {
        if (StringUtils.isBlank(tenantCode)) {
            return tenantCode;
        }
        return tenantCode.trim();
    }

    private String normalizeDomain(String domain) {
        if (StringUtils.isBlank(domain)) {
            return domain;
        }
        String normalized = domain.trim().toLowerCase(Locale.ROOT);
        int colonIndex = normalized.indexOf(':');
        return colonIndex > -1 ? normalized.substring(0, colonIndex) : normalized;
    }

    private String generateSecret(String prefix) {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return prefix + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private SysTenantCreateResultVo buildCreateResult(SysTenant tenant,
                                                      SysTenantDatasource datasource,
                                                      SysTenantSnailAiApp snailAiApp,
                                                      McpCredentialBuildResult credentialResult) {
        SysTenantCreateResultVo result = new SysTenantCreateResultVo();
        result.setTenantId(tenant.getTenantId());
        result.setTenantCode(tenant.getTenantCode());
        result.setTenantName(tenant.getTenantName());
        result.setDomain(tenant.getDomain());
        result.setStatus(tenant.getStatus());
        result.setDsKey(datasource.getDsKey());
        if (snailAiApp != null) {
            result.setSnailAiAppId(snailAiApp.getAppId());
        }
        if (credentialResult.credential() != null) {
            result.setMcpClientId(credentialResult.credential().getMcpClientId());
            result.setMcpSecret(credentialResult.plainSecret());
        }
        return result;
    }

    private record McpCredentialBuildResult(SysTenantMcpCredential credential, String plainSecret) {
    }
}
