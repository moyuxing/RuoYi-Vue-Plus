package org.dromara.common.tenant.service;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.constant.TenantConstants;
import org.dromara.common.tenant.domain.TenantMcpCredential;
import org.dromara.common.tenant.properties.TenantProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tenant MCP credential validation.
 *
 * @author codex
 */
@RequiredArgsConstructor
public class TenantMcpCredentialService {

    private static final String ENABLED_STATUS = "ENABLED";

    private final JdbcTemplate jdbcTemplate;

    private final TenantSecretResolver tenantSecretResolver;

    private final TenantProperties tenantProperties;

    private final Map<String, Long> nonceCache = new ConcurrentHashMap<>();

    public void validate(String tenantCode, String clientId, String timestamp, String nonce,
                         String signature, String method, String path, String queryString) {
        if (!tenantProperties.getMcp().isAuthEnabled()) {
            return;
        }
        if (StringUtils.isAnyBlank(tenantCode, clientId, timestamp, nonce, signature)) {
            throw new ServiceException("MCP tenant authentication headers are required");
        }
        long timestampMillis = parseTimestamp(timestamp);
        validateTimestamp(timestampMillis);
        validateNonce(clientId, nonce, timestampMillis);

        TenantMcpCredential credential = queryEnabledCredential(tenantCode, clientId);
        if (credential == null) {
            throw new ServiceException("MCP credential is invalid");
        }
        if (credential.getExpireTime() != null && credential.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new ServiceException("MCP credential has expired");
        }

        String secret = tenantSecretResolver.resolveMcpSecret(tenantCode, credential.getSecretCipher());
        String payload = buildPayload(tenantCode, clientId, timestamp, nonce, method, path, queryString);
        String expected = hmacSha256Base64(payload, secret);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8))) {
            throw new ServiceException("MCP signature is invalid");
        }
    }

    private TenantMcpCredential queryEnabledCredential(String tenantCode, String clientId) {
        DynamicDataSourceContextHolder.push(TenantConstants.MASTER_DS_KEY);
        try {
            String sql = "select id, tenant_id, tenant_code, snail_ai_app_id, mcp_client_id, secret_cipher, status, expire_time "
                + "from sys_tenant_mcp_credential "
                + "where tenant_code = ? and mcp_client_id = ? and status = ?";
            return jdbcTemplate.query(sql, new CredentialRowMapper(), tenantCode, clientId, ENABLED_STATUS)
                .stream()
                .findFirst()
                .orElse(null);
        } finally {
            DynamicDataSourceContextHolder.poll();
        }
    }

    private long parseTimestamp(String timestamp) {
        try {
            long value = Long.parseLong(timestamp);
            return timestamp.length() <= 10 ? value * 1000 : value;
        } catch (NumberFormatException e) {
            throw new ServiceException("MCP timestamp is invalid");
        }
    }

    private void validateTimestamp(long timestampMillis) {
        long now = Instant.now().toEpochMilli();
        long toleranceMillis = tenantProperties.getMcp().getTimestampToleranceSeconds() * 1000;
        if (Math.abs(now - timestampMillis) > toleranceMillis) {
            throw new ServiceException("MCP timestamp is expired");
        }
    }

    private void validateNonce(String clientId, String nonce, long timestampMillis) {
        cleanupNonceCache();
        String key = clientId + StringUtils.COLON + nonce;
        Long exists = nonceCache.putIfAbsent(key, timestampMillis);
        if (exists != null) {
            throw new ServiceException("MCP nonce has been used");
        }
    }

    private void cleanupNonceCache() {
        TenantProperties.Mcp mcp = tenantProperties.getMcp();
        int maxSize = Math.max(mcp.getNonceCacheMaxSize(), 100);
        long minTimestamp = Instant.now().minusSeconds(mcp.getTimestampToleranceSeconds()).toEpochMilli();
        nonceCache.entrySet().removeIf(entry -> entry.getValue() < minTimestamp);
        if (nonceCache.size() <= maxSize) {
            return;
        }
        nonceCache.entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .limit(nonceCache.size() - maxSize)
            .map(Map.Entry::getKey)
            .toList()
            .forEach(nonceCache::remove);
    }

    public String buildPayload(String tenantCode, String clientId, String timestamp, String nonce,
                               String method, String path, String queryString) {
        Map<String, String> parts = new LinkedHashMap<>();
        parts.put("tenantCode", StringUtils.trimToEmpty(tenantCode));
        parts.put("clientId", StringUtils.trimToEmpty(clientId));
        parts.put("timestamp", StringUtils.trimToEmpty(timestamp));
        parts.put("nonce", StringUtils.trimToEmpty(nonce));
        parts.put("method", StringUtils.upperCase(StringUtils.trimToEmpty(method)));
        parts.put("path", StringUtils.trimToEmpty(path));
        parts.put("query", StringUtils.trimToEmpty(queryString));
        return String.join("\n", parts.values());
    }

    public String hmacSha256Base64(String payload, String secret) {
        if (StringUtils.isBlank(secret)) {
            throw new ServiceException("MCP secret is blank");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new ServiceException("MCP signature calculation failed", e);
        }
    }

    private static class CredentialRowMapper implements RowMapper<TenantMcpCredential> {
        @Override
        public TenantMcpCredential mapRow(ResultSet rs, int rowNum) throws SQLException {
            TenantMcpCredential credential = new TenantMcpCredential();
            credential.setId(rs.getLong("id"));
            credential.setTenantId(rs.getLong("tenant_id"));
            credential.setTenantCode(rs.getString("tenant_code"));
            credential.setSnailAiAppId(rs.getString("snail_ai_app_id"));
            credential.setMcpClientId(rs.getString("mcp_client_id"));
            credential.setSecretCipher(rs.getString("secret_cipher"));
            credential.setStatus(rs.getString("status"));
            credential.setExpireTime(getLocalDateTime(rs, "expire_time"));
            return credential;
        }

        private LocalDateTime getLocalDateTime(ResultSet rs, String columnLabel) throws SQLException {
            java.sql.Timestamp timestamp = rs.getTimestamp(columnLabel);
            if (timestamp == null) {
                return null;
            }
            return LocalDateTime.ofInstant(timestamp.toInstant(), ZoneId.systemDefault());
        }
    }
}
