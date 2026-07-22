package org.dromara.common.tenant.service;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.constant.TenantConstants;
import org.dromara.common.tenant.context.TenantContext;
import org.dromara.common.tenant.domain.TenantSnailAiApp;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Tenant SnailAI app lookup service.
 *
 * @author codex
 */
@RequiredArgsConstructor
public class TenantSnailAiAppService {

    private static final String ENABLED_STATUS = "ENABLED";

    private final JdbcTemplate jdbcTemplate;

    private final TenantSecretResolver tenantSecretResolver;

    public TenantSnailAiApp getCurrentTenantApp() {
        String tenantCode = TenantContext.getTenantCode();
        if (StringUtils.isBlank(tenantCode)) {
            return null;
        }
        return getByTenantCode(tenantCode);
    }

    public TenantSnailAiApp getByTenantCode(String tenantCode) {
        DynamicDataSourceContextHolder.push(TenantConstants.MASTER_DS_KEY);
        try {
            String sql = "select id, tenant_id, tenant_code, server_base_url, grpc_host, grpc_port, openapi_base_url, "
                + "app_id, app_token_cipher, template_app_id, status "
                + "from sys_tenant_snail_ai_app where tenant_code = ? and status = ?";
            TenantSnailAiApp app = jdbcTemplate.query(sql, new AppRowMapper(), tenantCode, ENABLED_STATUS)
                .stream()
                .findFirst()
                .orElse(null);
            if (app == null) {
                throw new ServiceException("Tenant SnailAI app not found: " + tenantCode);
            }
            app.setAppTokenCipher(tenantSecretResolver.resolveSnailAiAppToken(tenantCode, app.getAppTokenCipher()));
            return app;
        } finally {
            DynamicDataSourceContextHolder.poll();
        }
    }

    private static class AppRowMapper implements RowMapper<TenantSnailAiApp> {
        @Override
        public TenantSnailAiApp mapRow(ResultSet rs, int rowNum) throws SQLException {
            TenantSnailAiApp app = new TenantSnailAiApp();
            app.setId(rs.getLong("id"));
            app.setTenantId(rs.getLong("tenant_id"));
            app.setTenantCode(rs.getString("tenant_code"));
            app.setServerBaseUrl(rs.getString("server_base_url"));
            app.setGrpcHost(rs.getString("grpc_host"));
            app.setGrpcPort(getInteger(rs, "grpc_port"));
            app.setOpenapiBaseUrl(rs.getString("openapi_base_url"));
            app.setAppId(rs.getString("app_id"));
            app.setAppTokenCipher(rs.getString("app_token_cipher"));
            app.setTemplateAppId(rs.getString("template_app_id"));
            app.setStatus(rs.getString("status"));
            return app;
        }

        private Integer getInteger(ResultSet rs, String columnLabel) throws SQLException {
            int value = rs.getInt(columnLabel);
            return rs.wasNull() ? null : value;
        }
    }
}
