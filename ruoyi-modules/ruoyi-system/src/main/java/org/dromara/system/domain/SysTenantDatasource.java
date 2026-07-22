package org.dromara.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 租户数据源配置 sys_tenant_datasource。
 *
 * @author codex
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant_datasource")
public class SysTenantDatasource extends BaseEntity {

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
     * dynamic-datasource 数据源 key。
     */
    private String dsKey;

    /**
     * 数据库类型。
     */
    private String dbType;

    /**
     * 驱动类名。
     */
    private String driverClassName;

    /**
     * JDBC URL。
     */
    private String jdbcUrl;

    /**
     * 用户名。
     */
    private String username;

    /**
     * 数据库密码密文。
     */
    private String passwordCipher;

    /**
     * 连接池最小空闲连接数。
     */
    private Integer poolMinIdle;

    /**
     * 连接池最大连接数。
     */
    private Integer poolMaxSize;

    /**
     * 是否懒加载。
     */
    private Boolean lazy;

    /**
     * 状态：ENABLED/DISABLED。
     */
    private String status;

}
