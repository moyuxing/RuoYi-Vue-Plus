package org.dromara.common.tenant.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 多租户常量。
 *
 * @author codex
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantConstants {

    public static final String MASTER_DS_KEY = "master";

    public static final String SOURCE_HTTP = "HTTP";

    public static final String SOURCE_MCP = "MCP";

    public static final String SOURCE_JOB = "JOB";

    public static final String SOURCE_SYSTEM = "SYSTEM";

}
