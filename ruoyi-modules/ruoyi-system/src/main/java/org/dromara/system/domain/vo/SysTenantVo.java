package org.dromara.system.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.system.domain.SysTenant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 租户视图对象。
 *
 * @author codex
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = SysTenant.class)
public class SysTenantVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "租户ID")
    private Long tenantId;

    @ExcelProperty(value = "租户编码")
    private String tenantCode;

    @ExcelProperty(value = "租户名称")
    private String tenantName;

    @ExcelProperty(value = "域名")
    private String domain;

    @ExcelProperty(value = "状态")
    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private SysTenantDatasourceVo datasource;

    private SysTenantSnailAiAppVo snailAiApp;

    private SysTenantMcpCredentialVo mcpCredential;

}
