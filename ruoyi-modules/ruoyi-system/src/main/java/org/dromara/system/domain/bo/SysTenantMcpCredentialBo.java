package org.dromara.system.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.system.domain.SysTenantMcpCredential;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Tenant MCP credential business object.
 *
 * @author codex
 */
@Data
@AutoMapper(target = SysTenantMcpCredential.class, reverseConvertGenerate = false)
public class SysTenantMcpCredentialBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long tenantId;

    private String tenantCode;

    private String snailAiAppId;

    private String mcpClientId;

    private String secretCipher;

    private String status;

    private LocalDateTime expireTime;
}
