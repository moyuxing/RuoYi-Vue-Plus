package org.dromara.common.tenant.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.context.TenantContext;

/**
 * Tenant-aware key helpers.
 *
 * @author codex
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantKeyUtils {

    public static final String PREFIX = "tenant";

    public static String withTenantPrefix(String key) {
        String tenantCode = TenantContext.getTenantCode();
        if (StringUtils.isBlank(tenantCode) || StringUtils.isBlank(key)) {
            return key;
        }
        String prefix = PREFIX + StringUtils.COLON + tenantCode + StringUtils.COLON;
        return key.startsWith(prefix) ? key : prefix + key;
    }
}
