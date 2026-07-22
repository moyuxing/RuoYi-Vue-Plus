package org.dromara.ai.service;

import com.aizuda.snail.ai.common.execption.SnailAiException;
import com.aizuda.snail.ai.common.model.PageResult;
import com.aizuda.snail.ai.common.model.Result;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiAgentIdentityRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiAgentQueryRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiAgentVO;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiChatRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiChatSyncResponse;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiConversationIdentityRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiCreateConversationRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiConversationVO;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiMessageVO;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiUserQueryRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiUserRegisterRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiUserVO;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.tenant.context.TenantContext;
import org.dromara.common.tenant.domain.TenantSnailAiApp;
import org.dromara.common.tenant.service.TenantSnailAiAppService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Tenant-aware SnailAI OpenAPI client.
 *
 * @author codex
 */
@Service
@RequiredArgsConstructor
public class TenantSnailAiOpenApiClient {

    private static final String USER_REGISTER_PATH = "/openapi/v1/user/register";
    private static final String USER_AGENTS_PATH = "/openapi/v1/user/agents";
    private static final String AGENTS_PATH = "/openapi/v1/agents";
    private static final String CONVERSATIONS_PATH = "/openapi/v1/agent/conversations";
    private static final String CONVERSATION_MESSAGES_PATH = "/openapi/v1/agent/conversations/messages";
    private static final String CHAT_SYNC_PATH = "/openapi/v1/agent/chat/sync";

    private static final String APP_ID_HEADER = "Snail-Ai-App-Id";

    private static final String TOKEN_HEADER = "Snail-Ai-Token";

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private final TenantSnailAiAppService tenantSnailAiAppService;

    @Value("${snail-ai.openapi-base-url:}")
    private String defaultOpenapiBaseUrl;

    @Value("${snail-ai.server.host:127.0.0.1}")
    private String defaultServerHost;

    @Value("${snail-ai.open-api.web-port:8900}")
    private Integer defaultOpenapiWebPort;

    @Value("${snail-ai.open-api.https:false}")
    private Boolean defaultOpenapiHttps;

    @Value("${snail-ai.open-api.prefix:snail-ai}")
    private String defaultOpenapiPrefix;

    @Value("${snail-ai.app-id:}")
    private String defaultAppId;

    @Value("${snail-ai.token:}")
    private String defaultAppToken;

    public Result<OpenApiUserVO> registerUser(OpenApiUserRegisterRequest request) {
        return post(USER_REGISTER_PATH, request, new TypeReference<Result<OpenApiUserVO>>() {
        });
    }

    public Result<List<OpenApiAgentVO>> listUserAgents(OpenApiUserQueryRequest request) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("openId", request.getOpenId());
        return get(USER_AGENTS_PATH, query, new TypeReference<Result<List<OpenApiAgentVO>>>() {
        });
    }

    public PageResult<List<OpenApiAgentVO>> listAgents(OpenApiAgentQueryRequest request) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("page", request.getPage());
        query.put("size", request.getSize());
        return get(AGENTS_PATH, query, new TypeReference<PageResult<List<OpenApiAgentVO>>>() {
        });
    }

    public Result<OpenApiAgentVO> getAgent(OpenApiAgentIdentityRequest request) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("agentId", request.getAgentId());
        return get("/openapi/v1/agent", query, new TypeReference<Result<OpenApiAgentVO>>() {
        });
    }

    public Result<OpenApiConversationVO> createConversation(OpenApiCreateConversationRequest request) {
        return post(CONVERSATIONS_PATH, request, new TypeReference<Result<OpenApiConversationVO>>() {
        });
    }

    public Result<List<OpenApiMessageVO>> getMessages(OpenApiConversationIdentityRequest request) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("conversationId", request.getConversationId());
        query.put("agentId", request.getAgentId());
        query.put("openId", request.getOpenId());
        return get(CONVERSATION_MESSAGES_PATH, query, new TypeReference<Result<List<OpenApiMessageVO>>>() {
        });
    }

    public Result<OpenApiChatSyncResponse> chatSync(OpenApiChatRequest request) {
        return post(CHAT_SYNC_PATH, request, new TypeReference<Result<OpenApiChatSyncResponse>>() {
        });
    }

    private <T> T get(String path, Map<String, Object> query, TypeReference<T> responseType) {
        TenantSnailAiApp app = getCurrentTenantApp();
        return send(HttpRequest.newBuilder()
            .uri(URI.create(normalizeBaseUrl(app.getOpenapiBaseUrl()) + path + buildQuery(query)))
            .header("Accept", "application/json")
            .header(APP_ID_HEADER, app.getAppId())
            .header(TOKEN_HEADER, app.getAppTokenCipher())
            .GET()
            .build(), responseType);
    }

    private <T> T post(String path, Object request, TypeReference<T> responseType) {
        TenantSnailAiApp app = getCurrentTenantApp();
        return send(HttpRequest.newBuilder()
            .uri(URI.create(normalizeBaseUrl(app.getOpenapiBaseUrl()) + path))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header(APP_ID_HEADER, app.getAppId())
            .header(TOKEN_HEADER, app.getAppTokenCipher())
            .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.toJsonString(request), StandardCharsets.UTF_8))
            .build(), responseType);
    }

    private <T> T send(HttpRequest request, TypeReference<T> responseType) {
        try {
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 400) {
                throw new SnailAiException("SnailAI OpenAPI request failed: HTTP " + response.statusCode());
            }
            return JsonUtils.parseObject(response.body(), responseType);
        } catch (SnailAiException e) {
            throw e;
        } catch (Exception e) {
            throw new SnailAiException("SnailAI OpenAPI request failed", e);
        }
    }

    private TenantSnailAiApp getCurrentTenantApp() {
        TenantSnailAiApp app = StringUtils.isBlank(TenantContext.getTenantCode())
            ? buildDefaultApp()
            : tenantSnailAiAppService.getCurrentTenantApp();
        if (app == null) {
            throw new SnailAiException("当前租户 SnailAI 应用配置为空");
        }
        if (StringUtils.isAnyBlank(app.getOpenapiBaseUrl(), app.getAppId(), app.getAppTokenCipher())) {
            throw new SnailAiException("当前租户 SnailAI 应用配置不完整");
        }
        return app;
    }

    private TenantSnailAiApp buildDefaultApp() {
        TenantSnailAiApp app = new TenantSnailAiApp();
        app.setOpenapiBaseUrl(resolveDefaultOpenapiBaseUrl());
        app.setAppId(defaultAppId);
        app.setAppTokenCipher(defaultAppToken);
        return app;
    }

    private String resolveDefaultOpenapiBaseUrl() {
        if (StringUtils.isNotBlank(defaultOpenapiBaseUrl)) {
            return defaultOpenapiBaseUrl;
        }
        if (StringUtils.isAnyBlank(defaultServerHost, defaultOpenapiPrefix) || defaultOpenapiWebPort == null) {
            return "";
        }
        String protocol = Boolean.TRUE.equals(defaultOpenapiHttps) ? "https" : "http";
        return protocol + "://" + defaultServerHost + ":" + defaultOpenapiWebPort + "/" + defaultOpenapiPrefix;
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (StringUtils.isBlank(baseUrl)) {
            return "";
        }
        String normalized = baseUrl.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String buildQuery(Map<String, Object> query) {
        if (query == null || query.isEmpty()) {
            return "";
        }
        StringJoiner joiner = new StringJoiner("&", "?", "");
        for (Map.Entry<String, Object> entry : query.entrySet()) {
            if (entry.getValue() != null) {
                joiner.add(encode(entry.getKey()) + "=" + encode(entry.getValue()));
            }
        }
        String value = joiner.toString();
        return "?".equals(value) ? "" : value;
    }

    private String encode(Object value) {
        return URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8);
    }
}
