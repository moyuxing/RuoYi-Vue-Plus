package org.dromara.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * Tenant MCP credential sys_tenant_mcp_credential.
 *
 * @author codex
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant_mcp_credential")
public class SysTenantMcpCredential extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long tenantId;

    private String tenantCode;

    private String snailAiAppId;

    private String mcpClientId;

    private String secretCipher;

    private String status;

    private LocalDateTime expireTime;
}
