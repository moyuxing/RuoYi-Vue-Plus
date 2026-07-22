package org.dromara.common.tenant.context;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;

import java.util.function.Supplier;

/**
 * 当前线程租户上下文。
 *
 * @author codex
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantContext {

    private static final ThreadLocal<TenantInfo> CONTEXT = new ThreadLocal<>();

    public static void set(TenantInfo tenantInfo) {
        CONTEXT.set(tenantInfo);
    }

    public static TenantInfo get() {
        return CONTEXT.get();
    }

    public static TenantInfo require() {
        TenantInfo tenantInfo = get();
        if (tenantInfo == null) {
            throw new ServiceException("租户上下文不存在");
        }
        return tenantInfo;
    }

    public static String getTenantCode() {
        TenantInfo tenantInfo = get();
        return tenantInfo == null ? null : tenantInfo.getTenantCode();
    }

    public static String getDsKey() {
        TenantInfo tenantInfo = get();
        return tenantInfo == null ? null : tenantInfo.getDsKey();
    }

    public static void clear() {
        CONTEXT.remove();
    }

    public static void runAs(TenantInfo tenantInfo, Runnable runnable) {
        TenantInfo previous = get();
        boolean pushed = false;
        try {
            set(tenantInfo);
            if (tenantInfo != null && StringUtils.isNotBlank(tenantInfo.getDsKey())) {
                DynamicDataSourceContextHolder.push(tenantInfo.getDsKey());
                pushed = true;
            }
            runnable.run();
        } finally {
            if (pushed) {
                DynamicDataSourceContextHolder.poll();
            }
            restore(previous);
        }
    }

    public static <T> T supplyAs(TenantInfo tenantInfo, Supplier<T> supplier) {
        TenantInfo previous = get();
        boolean pushed = false;
        try {
            set(tenantInfo);
            if (tenantInfo != null && StringUtils.isNotBlank(tenantInfo.getDsKey())) {
                DynamicDataSourceContextHolder.push(tenantInfo.getDsKey());
                pushed = true;
            }
            return supplier.get();
        } finally {
            if (pushed) {
                DynamicDataSourceContextHolder.poll();
            }
            restore(previous);
        }
    }

    private static void restore(TenantInfo previous) {
        if (previous == null) {
            clear();
        } else {
            set(previous);
        }
    }
}
