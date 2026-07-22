package org.dromara.common.tenant.service;

/**
 * 租户敏感配置解析器。
 *
 * @author codex
 */
public interface TenantSecretResolver {

    /**
     * 解析数据库密码。
     *
     * @param tenantCode     租户编码
     * @param passwordCipher master 中保存的密码密文
     * @return 可用于连接数据库的明文密码
     */
    String resolveDatasourcePassword(String tenantCode, String passwordCipher);

    /**
     * Resolve MCP shared secret.
     *
     * @param tenantCode   tenant code
     * @param secretCipher cipher text saved in master
     * @return plain shared secret
     */
    default String resolveMcpSecret(String tenantCode, String secretCipher) {
        return secretCipher;
    }

    /**
     * Resolve SnailAI app token.
     *
     * @param tenantCode     tenant code
     * @param appTokenCipher cipher text saved in master
     * @return plain app token
     */
    default String resolveSnailAiAppToken(String tenantCode, String appTokenCipher) {
        return appTokenCipher;
    }

    /**
     * Protect a sensitive value before it is persisted to master.
     *
     * @param tenantCode tenant code
     * @param plainText  plain value
     * @return persisted value
     */
    default String protectSecret(String tenantCode, String plainText) {
        return plainText;
    }

}
