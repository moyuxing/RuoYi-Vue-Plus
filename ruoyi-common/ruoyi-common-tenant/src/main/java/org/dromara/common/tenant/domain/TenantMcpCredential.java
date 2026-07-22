package org.dromara.common.tenant.domain;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Tenant MCP credential loaded from master.
 *
 * @author codex
 */
@Data
public class TenantMcpCredential {

    private Long id;

    private Long tenantId;

    private String tenantCode;

    private String snailAiAppId;

    private String mcpClientId;

    private String secretCipher;

    private String status;

    private LocalDateTime expireTime;
}
