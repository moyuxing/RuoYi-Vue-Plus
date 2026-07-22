package org.dromara.system.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.system.domain.SysTenantDatasource;

import java.io.Serial;
import java.io.Serializable;

/**
 * 租户数据源业务对象。
 *
 * @author codex
 */
@Data
@AutoMapper(target = SysTenantDatasource.class, reverseConvertGenerate = false)
public class SysTenantDatasourceBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long tenantId;

    private String tenantCode;

    private String dsKey;

    private String dbType;

    private String driverClassName;

    private String jdbcUrl;

    private String username;

    private String passwordCipher;

    private Integer poolMinIdle;

    private Integer poolMaxSize;

    private Boolean lazy;

    private String status;

}
