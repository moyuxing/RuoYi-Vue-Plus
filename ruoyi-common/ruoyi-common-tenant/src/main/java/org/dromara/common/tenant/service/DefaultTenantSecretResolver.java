package org.dromara.common.tenant.service;

import cn.hutool.crypto.SecureUtil;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.properties.TenantProperties;

import java.nio.charset.StandardCharsets;

/**
 * Default tenant sensitive value resolver.
 *
 * @author codex
 */
public class DefaultTenantSecretResolver implements TenantSecretResolver {

    private static final String AES_PREFIX = "aes:";

    private final TenantProperties tenantProperties;

    public DefaultTenantSecretResolver(TenantProperties tenantProperties) {
        this.tenantProperties = tenantProperties;
    }

    @Override
    public String resolveDatasourcePassword(String tenantCode, String passwordCipher) {
        return resolveSecret(passwordCipher);
    }

    @Override
    public String resolveMcpSecret(String tenantCode, String secretCipher) {
        return resolveSecret(secretCipher);
    }

    @Override
    public String resolveSnailAiAppToken(String tenantCode, String appTokenCipher) {
        return resolveSecret(appTokenCipher);
    }

    @Override
    public String protectSecret(String tenantCode, String plainText) {
        if (StringUtils.isBlank(plainText)) {
            return plainText;
        }
        TenantProperties.Secret secret = tenantProperties.getSecret();
        if (secret == null || !secret.isEncryptGeneratedSecrets() || StringUtils.isBlank(secret.getAesKey())) {
            return plainText;
        }
        validateAesKey(secret.getAesKey());
        return AES_PREFIX + SecureUtil.aes(secret.getAesKey().getBytes(StandardCharsets.UTF_8))
            .encryptBase64(plainText, StandardCharsets.UTF_8);
    }

    private String resolveSecret(String cipherText) {
        if (StringUtils.isBlank(cipherText)) {
            return cipherText;
        }
        if (!StringUtils.startsWith(cipherText, AES_PREFIX)) {
            return cipherText;
        }
        String aesKey = tenantProperties.getSecret() == null ? null : tenantProperties.getSecret().getAesKey();
        if (StringUtils.isBlank(aesKey)) {
            throw new ServiceException("tenant.secret.aes-key is required to decrypt tenant secret");
        }
        validateAesKey(aesKey);
        return SecureUtil.aes(aesKey.getBytes(StandardCharsets.UTF_8))
            .decryptStr(StringUtils.removeStart(cipherText, AES_PREFIX), StandardCharsets.UTF_8);
    }

    private void validateAesKey(String aesKey) {
        int length = aesKey == null ? 0 : aesKey.length();
        if (length != 16 && length != 24 && length != 32) {
            throw new ServiceException("tenant.secret.aes-key length must be 16, 24, or 32");
        }
    }
}
