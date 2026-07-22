package org.dromara.system.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.system.domain.SysTenantMcpCredential;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Tenant MCP credential view object.
 *
 * @author codex
 */
@Data
@AutoMapper(target = SysTenantMcpCredential.class)
public class SysTenantMcpCredentialVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long tenantId;

    private String tenantCode;

    private String snailAiAppId;

    private String mcpClientId;

    private String status;

    private LocalDateTime expireTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
