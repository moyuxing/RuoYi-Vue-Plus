package org.dromara.system.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Tenant creation result.
 *
 * @author codex
 */
@Data
public class SysTenantCreateResultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long tenantId;

    private String tenantCode;

    private String tenantName;

    private String domain;

    private String status;

    private String dsKey;

    private String snailAiAppId;

    private String mcpClientId;

    /**
     * Plain MCP secret. It is returned only once when the system generates it.
     */
    private String mcpSecret;

}
