package org.dromara.common.tenant.filter;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.constant.TenantConstants;
import org.dromara.common.tenant.context.TenantContext;
import org.dromara.common.tenant.context.TenantInfo;
import org.dromara.common.tenant.properties.TenantProperties;
import org.dromara.common.tenant.service.TenantMcpCredentialService;
import org.dromara.common.tenant.service.TenantRegistryService;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

/**
 * 根据请求域名解析租户并切换动态数据源。
 *
 * @author codex
 */
@RequiredArgsConstructor
public class TenantResolveFilter extends OncePerRequestFilter {

    private final TenantProperties tenantProperties;

    private final TenantRegistryService tenantRegistryService;

    private final TenantMcpCredentialService tenantMcpCredentialService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!tenantProperties.isEnabled()) {
            return true;
        }
        if (isManagementHost(resolveDomain(request))) {
            return true;
        }
        String path = request.getServletPath();
        return tenantProperties.getExcludePaths().stream()
            .filter(StringUtils::isNotBlank)
            .anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String domain = resolveDomain(request);
        boolean mcpRequest = isMcpRequest(request);
        TenantInfo tenantInfo = resolveTenant(request, domain, mcpRequest);
        tenantInfo.setSource(mcpRequest ? TenantConstants.SOURCE_MCP : TenantConstants.SOURCE_HTTP);
        TenantContext.set(tenantInfo);
        DynamicDataSourceContextHolder.push(tenantInfo.getDsKey());
        try {
            filterChain.doFilter(request, response);
        } finally {
            DynamicDataSourceContextHolder.poll();
            TenantContext.clear();
        }
    }

    private TenantInfo resolveTenant(HttpServletRequest request, String domain, boolean mcpRequest) {
        if (mcpRequest) {
            String tenantCode = resolveTenantCode(request);
            validateMcpRequest(request, tenantCode);
            return tenantRegistryService.resolveByTenantCode(tenantCode);
        }
        if (isLocalHost(domain) && StringUtils.isNotBlank(tenantProperties.getDefaultTenantCode())) {
            return tenantRegistryService.resolveByTenantCode(tenantProperties.getDefaultTenantCode());
        }
        return tenantRegistryService.resolveByDomain(domain);
    }

    private void validateMcpRequest(HttpServletRequest request, String tenantCode) {
        if (!tenantProperties.getMcp().isAuthEnabled()) {
            return;
        }
        tenantMcpCredentialService.validate(
            tenantCode,
            request.getHeader(tenantProperties.getMcp().getClientIdHeader()),
            request.getHeader(tenantProperties.getMcp().getTimestampHeader()),
            request.getHeader(tenantProperties.getMcp().getNonceHeader()),
            request.getHeader(tenantProperties.getMcp().getSignatureHeader()),
            request.getMethod(),
            request.getServletPath(),
            request.getQueryString()
        );
    }

    private String resolveTenantCode(HttpServletRequest request) {
        String headerName = tenantProperties.getTenantCodeHeader();
        String tenantCode = StringUtils.isNotBlank(headerName) ? request.getHeader(headerName) : null;
        if (StringUtils.isBlank(tenantCode) && StringUtils.isNotBlank(tenantProperties.getTenantCodeParameter())) {
            tenantCode = request.getParameter(tenantProperties.getTenantCodeParameter());
        }
        return StringUtils.trim(tenantCode);
    }

    private String resolveDomain(HttpServletRequest request) {
        String headerName = tenantProperties.getForwardedHostHeader();
        String host = StringUtils.isNotBlank(headerName) ? request.getHeader(headerName) : null;
        if (StringUtils.isBlank(host)) {
            host = request.getHeader("Host");
        }
        if (StringUtils.isBlank(host)) {
            host = request.getServerName();
        }
        return normalizeHost(host);
    }

    private boolean isMcpRequest(HttpServletRequest request) {
        String path = request.getServletPath();
        return tenantProperties.getMcp().getPaths().stream()
            .filter(StringUtils::isNotBlank)
            .anyMatch(path::startsWith);
    }

    private boolean isLocalHost(String domain) {
        return tenantProperties.getLocalHosts().stream()
            .filter(StringUtils::isNotBlank)
            .map(this::normalizeHost)
            .anyMatch(x -> x.equals(domain));
    }

    private boolean isManagementHost(String domain) {
        return tenantProperties.getManagementHosts().stream()
            .filter(StringUtils::isNotBlank)
            .map(this::normalizeHost)
            .anyMatch(x -> x.equals(domain));
    }

    private String normalizeHost(String host) {
        if (StringUtils.isBlank(host)) {
            return "";
        }
        String normalized = host.trim().toLowerCase(Locale.ROOT);
        int commaIndex = normalized.indexOf(',');
        if (commaIndex > -1) {
            normalized = normalized.substring(0, commaIndex).trim();
        }
        int colonIndex = normalized.indexOf(':');
        return colonIndex > -1 ? normalized.substring(0, colonIndex) : normalized;
    }
}
