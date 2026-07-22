package org.dromara.common.tenant.context;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 租户上下文信息。
 *
 * @author codex
 */
@Data
public class TenantInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long tenantId;

    private String tenantCode;

    private String domain;

    private String dsKey;

    private String snailAiAppId;

    private String source;

    private Long userId;

}
