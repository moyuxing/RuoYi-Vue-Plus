package org.dromara.common.tenant.domain;

import lombok.Data;

/**
 * Tenant SnailAI app config loaded from master.
 *
 * @author codex
 */
@Data
public class TenantSnailAiApp {

    private Long id;

    private Long tenantId;

    private String tenantCode;

    private String serverBaseUrl;

    private String grpcHost;

    private Integer grpcPort;

    private String openapiBaseUrl;

    private String appId;

    private String appTokenCipher;

    private String templateAppId;

    private String status;
}
