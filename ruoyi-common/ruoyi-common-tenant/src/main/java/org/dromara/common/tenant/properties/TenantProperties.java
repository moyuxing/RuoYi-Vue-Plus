package org.dromara.common.tenant.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 多租户配置。
 *
 * @author codex
 */
@Data
@ConfigurationProperties(prefix = "tenant")
public class TenantProperties {

    /**
     * 是否开启多租户。
     */
    private boolean enabled = false;

    /**
     * 本地开发默认域名映射的租户编码。
     */
    private String defaultTenantCode;

    /**
     * 创建租户时域名为空，则使用 tenantCode + "." + defaultDomainSuffix。
     */
    private String defaultDomainSuffix;

    /**
     * 本地开发可 fallback 到默认租户的 Host。
     */
    private List<String> localHosts = new ArrayList<>(List.of("localhost", "127.0.0.1"));

    /**
     * Hosts that keep using the master datasource for global administration.
     */
    private List<String> managementHosts = new ArrayList<>();

    /**
     * 是否在启动时从 master 加载并注册租户数据源。
     */
    private boolean loadOnStartup = true;

    /**
     * 反向代理可信 Host Header。为空时使用请求 Host。
     */
    private String forwardedHostHeader = "X-Forwarded-Host";

    /**
     * 非域名入口传递租户编码的 Header。
     */
    private String tenantCodeHeader = "X-Tenant-Code";

    /**
     * 非域名入口传递租户编码的请求参数。
     */
    private String tenantCodeParameter = "tenantCode";

    /**
     * 不需要租户上下文的路径前缀。
     */
    private List<String> excludePaths = new ArrayList<>(List.of(
        "/actuator",
        "/error",
        "/favicon.ico",
        "/static",
        "/api-docs"
    ));

    /**
     * 创建租户时使用的默认 SnailAI Server 基础地址。
     */
    private String defaultSnailAiServerBaseUrl;

    /**
     * 创建租户时使用的默认 SnailAI gRPC 主机。
     */
    private String defaultSnailAiGrpcHost;

    /**
     * 创建租户时使用的默认 SnailAI gRPC 端口。
     */
    private Integer defaultSnailAiGrpcPort;

    /**
     * 创建租户时使用的默认 SnailAI OpenAPI 基础地址。
     */
    private String defaultSnailAiOpenapiBaseUrl;

    /**
     * 创建租户时复制的 SnailAI 模板应用 ID。
     */
    private String defaultSnailAiTemplateAppId;

    /**
     * Default SnailAI app token used only when tenant creation does not provide one.
     */
    private String defaultSnailAiAppToken;

    /**
     * 创建租户时默认生成 SnailAI 应用配置。
     */
    private boolean autoCreateSnailAiApp = true;

    /**
     * 创建租户时默认生成 MCP 凭证。
     */
    private boolean autoCreateMcpCredential = true;

    /**
     * 创建租户时使用的默认数据源配置。
     */
    private DefaultDatasource defaultDatasource = new DefaultDatasource();

    /**
     * Sensitive value protection.
     */
    private Secret secret = new Secret();

    /**
     * MCP tenant authentication.
     */
    private Mcp mcp = new Mcp();

    /**
     * Tenant database initialization.
     */
    private DatabaseInitializer databaseInitializer = new DatabaseInitializer();

    @Data
    public static class Secret {

        /**
         * AES key used for values stored as aes:{base64Cipher}. Must be 16/24/32 bytes.
         */
        private String aesKey;

        /**
         * Store generated secrets with AES when aesKey is present.
         */
        private boolean encryptGeneratedSecrets = true;
    }

    @Data
    public static class DefaultDatasource {

        /**
         * DataSource key template. Supports {tenantCode} and {tenantCodeLower}.
         */
        private String dsKeyTemplate = "tenant_{tenantCode}";

        private String dbType = "mysql";

        private String driverClassName = "com.mysql.cj.jdbc.Driver";

        /**
         * JDBC URL template. Supports {tenantCode} and {tenantCodeLower}.
         */
        private String jdbcUrlTemplate;

        private String username;

        /**
         * Plain text or aes:{base64Cipher}; resolver stays compatible with both.
         */
        private String passwordCipher;

        private Integer poolMinIdle = 0;

        private Integer poolMaxSize = 5;

        private Boolean lazy = true;

        private String status = "ENABLED";
    }

    @Data
    public static class Mcp {

        /**
         * Enable HMAC validation for MCP requests.
         */
        private boolean authEnabled = true;

        /**
         * MCP endpoint path prefixes.
         */
        private List<String> paths = new ArrayList<>(List.of("/mcp"));

        private String clientIdHeader = "X-MCP-Client-Id";

        private String timestampHeader = "X-MCP-Timestamp";

        private String nonceHeader = "X-MCP-Nonce";

        private String signatureHeader = "X-MCP-Signature";

        /**
         * Accepted timestamp skew in seconds.
         */
        private long timestampToleranceSeconds = 300;

        /**
         * Max in-memory nonce entries retained by one JVM.
         */
        private int nonceCacheMaxSize = 10000;
    }

    @Data
    public static class DatabaseInitializer {

        /**
         * Enable tenant database initialization capability.
         */
        private boolean enabled = false;

        /**
         * Execute initialization automatically when a tenant is created.
         */
        private boolean initializeOnCreate = false;

        /**
         * Create tenant database before executing scripts.
         */
        private boolean createDatabase = false;

        /**
         * Execute init scripts even when the tenant database already exists.
         */
        private boolean initializeExistingDatabase = false;

        /**
         * Drop the tenant database when scripts fail after this request created it.
         */
        private boolean dropDatabaseOnInitializeFailure = true;

        /**
         * JDBC URL used to create tenant databases. Blank means derive from tenant JDBC URL.
         */
        private String maintenanceJdbcUrl;

        private String maintenanceDatabase;

        private String maintenanceUsername;

        private String maintenancePasswordCipher;

        private String databaseOwner;

        private String databaseEncoding = "UTF8";

        /**
         * Continue when one SQL statement fails.
         */
        private boolean continueOnError = false;

        /**
         * SQL statement separator. Use "^^^ END OF SCRIPT ^^^" to execute a whole script file once.
         */
        private String separator = ";";

        /**
         * Existing database is treated as initialized only when all marker tables exist.
         */
        private List<String> initializedMarkerTables = new ArrayList<>();

        /**
         * SQL script locations. Supports classpath:, file:, and relative filesystem paths.
         */
        private List<String> scripts = new ArrayList<>();
    }

}
