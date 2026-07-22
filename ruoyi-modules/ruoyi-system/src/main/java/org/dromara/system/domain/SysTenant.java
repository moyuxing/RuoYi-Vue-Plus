package org.dromara.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 租户主表 sys_tenant。
 *
 * @author codex
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant")
public class SysTenant extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 租户内部主键。
     */
    @TableId(value = "tenant_id")
    private Long tenantId;

    /**
     * 租户编码。
     */
    private String tenantCode;

    /**
     * 租户名称。
     */
    private String tenantName;

    /**
     * 租户唯一域名。
     */
    private String domain;

    /**
     * 状态：INITING/ENABLED/DISABLED/FAILED。
     */
    private String status;

    /**
     * 备注。
     */
    private String remark;

}
