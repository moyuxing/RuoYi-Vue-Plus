package org.dromara.system.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.system.domain.SysTenantSnailAiApp;

import java.io.Serial;
import java.io.Serializable;

/**
 * 租户 SnailAI 应用业务对象。
 *
 * @author codex
 */
@Data
@AutoMapper(target = SysTenantSnailAiApp.class, reverseConvertGenerate = false)
public class SysTenantSnailAiAppBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
