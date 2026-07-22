package org.dromara.system.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.system.domain.SysTenantSnailAiApp;

import java.io.Serial;
import java.io.Serializable;

/**
 * 租户 SnailAI 应用视图对象。
 *
 * @author codex
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = SysTenantSnailAiApp.class)
public class SysTenantSnailAiAppVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long tenantId;

    @ExcelProperty(value = "租户编码")
    private String tenantCode;

    private String serverBaseUrl;

    private String grpcHost;

    private Integer grpcPort;

    private String openapiBaseUrl;

    @ExcelProperty(value = "SnailAI应用ID")
    private String appId;

    private String appTokenCipher;

    private String templateAppId;

    @ExcelProperty(value = "状态")
    private String status;

}
