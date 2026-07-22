package org.dromara.system.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.system.domain.SysTenantDatasource;

import java.io.Serial;
import java.io.Serializable;

/**
 * 租户数据源视图对象。
 *
 * @author codex
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = SysTenantDatasource.class)
public class SysTenantDatasourceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long tenantId;

    @ExcelProperty(value = "租户编码")
    private String tenantCode;

    @ExcelProperty(value = "数据源key")
    private String dsKey;

    @ExcelProperty(value = "数据库类型")
    private String dbType;

    private String driverClassName;

    @ExcelProperty(value = "JDBC地址")
    private String jdbcUrl;

    @ExcelProperty(value = "数据库用户名")
    private String username;

    private String passwordCipher;

    private Integer poolMinIdle;

    private Integer poolMaxSize;

    private Boolean lazy;

    @ExcelProperty(value = "状态")
    private String status;

}
