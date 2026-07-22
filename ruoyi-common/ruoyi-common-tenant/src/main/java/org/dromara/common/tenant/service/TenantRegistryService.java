package org.dromara.common.tenant.service;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.constant.TenantConstants;
import org.dromara.common.tenant.context.TenantInfo;
import org.dromara.common.tenant.domain.TenantRegistry;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户注册表服务。
 *
 * @author codex
 */
@Slf4j
@RequiredArgsConstructor
public class TenantRegistryService {

    private static final String ENABLED_STATUS = "ENABLED";

    private final JdbcTemplate jdbcTemplate;

    private final Map<String, TenantRegistry> domainCache = new ConcurrentHashMap<>();

    private final Map<String, TenantRegistry> tenantCodeCache = new ConcurrentHashMap<>();

    public List<TenantRegistry> loadEnabledTenants() {
        DynamicDataSourceContextHolder.push(TenantConstants.MASTER_DS_KEY);
        try {
            String sql = "select "
                + "t.tenant_id, "
                + "t.tenant_code, "
                + "t.tenant_name, "
                + "t.domain, "
                + "ds.ds_key, "
                + "ds.db_type, "
                + "ds.driver_class_name, "
                + "ds.jdbc_url, "
                + "ds.username, "
                + "ds.password_cipher, "
                + "ds.pool_min_idle, "
                + "ds.pool_max_size, "
                + "ds.lazy, "
                + "ai.app_id as snail_ai_app_id "
                + "from sys_tenant t "
                + "join sys_tenant_datasource ds on ds.tenant_id = t.tenant_id and ds.status = ? "
                + "left join sys_tenant_snail_ai_app ai on ai.tenant_id = t.tenant_id and ai.status = ? "
                + "where t.status = ?";
            List<TenantRegistry> tenants = jdbcTemplate.query(sql,
                new TenantRegistryRowMapper(), ENABLED_STATUS, ENABLED_STATUS, ENABLED_STATUS);
            refreshCache(tenants);
            return tenants;
        } catch (Exception e) {
            log.warn("加载租户注册表失败，已跳过多租户数据源初始化: {}", e.getMessage());
            return List.of();
        } finally {
            DynamicDataSourceContextHolder.poll();
        }
    }

    public void refreshCache(List<TenantRegistry> tenants) {
        domainCache.clear();
        tenantCodeCache.clear();
        for (TenantRegistry tenant : tenants) {
            if (StringUtils.isNotBlank(tenant.getDomain())) {
                domainCache.put(normalizeDomain(tenant.getDomain()), tenant);
            }
            if (StringUtils.isNotBlank(tenant.getTenantCode())) {
                tenantCodeCache.put(tenant.getTenantCode(), tenant);
            }
        }
    }

    public TenantInfo resolveByDomain(String domain) {
        TenantRegistry tenant = domainCache.get(normalizeDomain(domain));
        if (tenant == null) {
            throw new ServiceException("租户域名未绑定: " + domain);
        }
        return toTenantInfo(tenant);
    }

    public TenantInfo resolveByTenantCode(String tenantCode) {
        TenantRegistry tenant = tenantCodeCache.get(tenantCode);
        if (tenant == null) {
            throw new ServiceException("租户不存在: " + tenantCode);
        }
        return toTenantInfo(tenant);
    }

    public TenantRegistry getRegistryByTenantCode(String tenantCode) {
        return tenantCodeCache.get(tenantCode);
    }

    private TenantInfo toTenantInfo(TenantRegistry tenant) {
        TenantInfo tenantInfo = new TenantInfo();
        tenantInfo.setTenantId(tenant.getTenantId());
        tenantInfo.setTenantCode(tenant.getTenantCode());
        tenantInfo.setDomain(tenant.getDomain());
        tenantInfo.setDsKey(tenant.getDsKey());
        tenantInfo.setSnailAiAppId(tenant.getSnailAiAppId());
        return tenantInfo;
    }

    private String normalizeDomain(String domain) {
        if (StringUtils.isBlank(domain)) {
            return "";
        }
        String normalized = domain.trim().toLowerCase(Locale.ROOT);
        int colonIndex = normalized.indexOf(':');
        return colonIndex > -1 ? normalized.substring(0, colonIndex) : normalized;
    }

    private static class TenantRegistryRowMapper implements RowMapper<TenantRegistry> {
        @Override
        public TenantRegistry mapRow(ResultSet rs, int rowNum) throws SQLException {
            TenantRegistry tenant = new TenantRegistry();
            tenant.setTenantId(rs.getLong("tenant_id"));
            tenant.setTenantCode(rs.getString("tenant_code"));
            tenant.setTenantName(rs.getString("tenant_name"));
            tenant.setDomain(rs.getString("domain"));
            tenant.setDsKey(rs.getString("ds_key"));
            tenant.setDbType(rs.getString("db_type"));
            tenant.setDriverClassName(rs.getString("driver_class_name"));
            tenant.setJdbcUrl(rs.getString("jdbc_url"));
            tenant.setUsername(rs.getString("username"));
            tenant.setPasswordCipher(rs.getString("password_cipher"));
            tenant.setPoolMinIdle(getInteger(rs, "pool_min_idle"));
            tenant.setPoolMaxSize(getInteger(rs, "pool_max_size"));
            tenant.setLazy(getBoolean(rs, "lazy"));
            tenant.setSnailAiAppId(rs.getString("snail_ai_app_id"));
            return tenant;
        }

        private Integer getInteger(ResultSet rs, String columnLabel) throws SQLException {
            int value = rs.getInt(columnLabel);
            return rs.wasNull() ? null : value;
        }

        private Boolean getBoolean(ResultSet rs, String columnLabel) throws SQLException {
            boolean value = rs.getBoolean(columnLabel);
            return rs.wasNull() ? null : value;
        }
    }
}
