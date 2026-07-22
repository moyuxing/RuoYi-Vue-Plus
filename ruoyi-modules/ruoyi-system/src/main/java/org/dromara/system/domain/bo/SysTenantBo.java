package org.dromara.system.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.system.domain.SysTenant;

import java.io.Serial;
import java.io.Serializable;

/**
 * 租户业务对象。
 *
 * @author codex
 */
@Data
@AutoMapper(target = SysTenant.class, reverseConvertGenerate = false)
public class SysTenantBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "租户ID不能为空", groups = {EditGroup.class})
    private Long tenantId;

    @NotBlank(message = "租户编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantCode;

    @NotBlank(message = "租户名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantName;

    @NotBlank(message = "租户域名不能为空", groups = {EditGroup.class})
    private String domain;

    private String status;

    private String remark;

    @Valid
    private SysTenantDatasourceBo datasource;

    private Boolean autoCreateSnailAiApp;

    @Valid
    private SysTenantSnailAiAppBo snailAiApp;

    private Boolean autoCreateMcpCredential;

    @Valid
    private SysTenantMcpCredentialBo mcpCredential;

}
