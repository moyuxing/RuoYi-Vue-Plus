package org.dromara.common.tenant.domain;

import lombok.Data;

/**
 * master 中的租户注册信息。
 *
 * @author codex
 */
@Data
public class TenantRegistry {

    private Long tenantId;

    private String tenantCode;

    private String tenantName;

    private String domain;

    private String dsKey;

    private String dbType;

    private String driverClassName;

    private String jdbcUrl;

    private String username;

    private String passwordCipher;

    private Integer poolMinIdle;

    private Integer poolMaxSize;

    private Boolean lazy;

    private String snailAiAppId;

}
