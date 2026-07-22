package org.dromara.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 租户 SnailAI 应用配置 sys_tenant_snail_ai_app。
 *
 * @author codex
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant_snail_ai_app")
public class SysTenantSnailAiApp extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键。
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 租户内部主键。
     */
    private Long tenantId;

    /**
     * 租户编码。
     */
    private String tenantCode;

    /**
     * Server 基础地址。
     */
    private String serverBaseUrl;

    /**
     * gRPC 主机。
     */
    private String grpcHost;

    /**
     * gRPC 端口。
     */
    private Integer grpcPort;

    /**
     * OpenAPI 基础地址。
     */
    private String openapiBaseUrl;

    /**
     * SnailAI 应用 ID。
     */
    private String appId;

    /**
     * SnailAI 应用 token 密文。
     */
    private String appTokenCipher;

    /**
     * 模板应用 ID。
     */
    private String templateAppId;

    /**
     * 状态：ENABLED/DISABLED。
     */
    private String status;

}
