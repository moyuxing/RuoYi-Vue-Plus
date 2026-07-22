package org.dromara.common.tenant.service;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.tenant.context.TenantInfo;
import org.dromara.common.tenant.domain.TenantRegistry;
import org.dromara.common.tenant.properties.TenantProperties;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tenant database schema/data initializer.
 *
 * @author codex
 */
@Slf4j
@RequiredArgsConstructor
public class TenantDatabaseInitializer {

    private final TenantProperties tenantProperties;

    private final TenantRegistryService tenantRegistryService;

    private final TenantDataSourceManager tenantDataSourceManager;

    private final TenantSecretResolver tenantSecretResolver;

    private final DynamicRoutingDataSource dynamicRoutingDataSource;

    private final ResourceLoader resourceLoader;

    public void initialize(String tenantCode) {
        if (!tenantProperties.getDatabaseInitializer().isEnabled()) {
            return;
        }
        TenantProperties.DatabaseInitializer initializer = tenantProperties.getDatabaseInitializer();
        TenantRegistry tenant = resolveTenantRegistry(tenantCode);
        boolean createdDatabase = createDatabaseIfNeeded(tenant);
        try {
            tenantDataSourceManager.registerTenant(tenant);
            DataSource dataSource = resolveDataSource(tenant);
            if (!shouldExecuteScripts(tenant, createdDatabase, dataSource, initializer)) {
                return;
            }
            ResourceDatabasePopulator populator = buildPopulator();
            populator.execute(dataSource);
        } catch (RuntimeException e) {
            cleanupCreatedDatabaseOnInitializeFailure(tenant, createdDatabase, initializer, e);
            throw e;
        }
    }

    public void reinitialize(String tenantCode) {
        if (!tenantProperties.getDatabaseInitializer().isEnabled()) {
            return;
        }
        TenantRegistry tenant = resolveTenantRegistry(tenantCode);
        dropTenantDatabase(tenant);
        initialize(tenantCode);
    }

    public void initializeCurrentTenant() {
        TenantInfo tenantInfo = org.dromara.common.tenant.context.TenantContext.require();
        initialize(tenantInfo.getTenantCode());
    }

    private TenantRegistry resolveTenantRegistry(String tenantCode) {
        TenantRegistry tenant = tenantRegistryService.getRegistryByTenantCode(tenantCode);
        if (tenant == null) {
            tenantRegistryService.loadEnabledTenants();
            tenant = tenantRegistryService.getRegistryByTenantCode(tenantCode);
        }
        if (tenant == null) {
            throw new ServiceException("Tenant registry not found: " + tenantCode);
        }
        return tenant;
    }

    private DataSource resolveDataSource(TenantRegistry tenant) {
        Map<String, DataSource> dataSources = dynamicRoutingDataSource.getDataSources();
        DataSource dataSource = dataSources.get(tenant.getDsKey());
        if (dataSource == null) {
            throw new ServiceException("Tenant datasource is not registered: " + tenant.getDsKey());
        }
        return dataSource;
    }

    private boolean createDatabaseIfNeeded(TenantRegistry tenant) {
        TenantProperties.DatabaseInitializer initializer = tenantProperties.getDatabaseInitializer();
        if (!initializer.isCreateDatabase()) {
            return true;
        }
        JdbcInfo jdbcInfo = parseJdbcUrl(tenant.getDbType(), tenant.getJdbcUrl(), initializer.getMaintenanceDatabase());
        String maintenanceJdbcUrl = StringUtils.blankToDefault(initializer.getMaintenanceJdbcUrl(), jdbcInfo.maintenanceJdbcUrl());
        if (StringUtils.isBlank(maintenanceJdbcUrl)) {
            throw new ServiceException("tenant.database-initializer.maintenance-jdbc-url or maintenance-database must be configured");
        }
        String username = StringUtils.blankToDefault(initializer.getMaintenanceUsername(), tenant.getUsername());
        String passwordCipher = StringUtils.blankToDefault(initializer.getMaintenancePasswordCipher(), tenant.getPasswordCipher());
        String password = tenantSecretResolver.resolveDatasourcePassword(tenant.getTenantCode(), passwordCipher);
        try {
            if (StringUtils.isNotBlank(tenant.getDriverClassName())) {
                Class.forName(tenant.getDriverClassName());
            }
            try (Connection connection = DriverManager.getConnection(maintenanceJdbcUrl, username, password)) {
                if (databaseExists(connection, tenant.getDbType(), jdbcInfo.databaseName())) {
                    log.info("Tenant database already exists, tenantCode={}, database={}", tenant.getTenantCode(), jdbcInfo.databaseName());
                    return false;
                }
                createDatabase(connection, tenant.getDbType(), jdbcInfo.databaseName(), initializer);
                log.info("Tenant database created, tenantCode={}, database={}", tenant.getTenantCode(), jdbcInfo.databaseName());
                return true;
            }
        } catch (Exception e) {
            throw new ServiceException("Create tenant database failed: " + jdbcInfo.databaseName(), e);
        }
    }

    private void cleanupCreatedDatabaseOnInitializeFailure(TenantRegistry tenant,
                                                           boolean createdDatabase,
                                                           TenantProperties.DatabaseInitializer initializer,
                                                           RuntimeException cause) {
        if (!createdDatabase || !initializer.isCreateDatabase() || !initializer.isDropDatabaseOnInitializeFailure()) {
            return;
        }
        try {
            dropTenantDatabase(tenant);
            log.warn("Tenant database dropped after initialization failure, tenantCode={}, dsKey={}",
                tenant.getTenantCode(), tenant.getDsKey());
        } catch (RuntimeException cleanupException) {
            cause.addSuppressed(cleanupException);
            log.error("Drop tenant database after initialization failure failed, tenantCode={}, dsKey={}",
                tenant.getTenantCode(), tenant.getDsKey(), cleanupException);
        }
    }

    private void dropTenantDatabase(TenantRegistry tenant) {
        TenantProperties.DatabaseInitializer initializer = tenantProperties.getDatabaseInitializer();
        if (!initializer.isCreateDatabase()) {
            throw new ServiceException("Drop tenant database requires tenant.database-initializer.create-database=true");
        }
        JdbcInfo jdbcInfo = parseJdbcUrl(tenant.getDbType(), tenant.getJdbcUrl(), initializer.getMaintenanceDatabase());
        String maintenanceJdbcUrl = StringUtils.blankToDefault(initializer.getMaintenanceJdbcUrl(), jdbcInfo.maintenanceJdbcUrl());
        if (StringUtils.isBlank(maintenanceJdbcUrl)) {
            throw new ServiceException("tenant.database-initializer.maintenance-jdbc-url or maintenance-database must be configured");
        }
        JdbcInfo maintenanceJdbcInfo = parseJdbcUrl(tenant.getDbType(), maintenanceJdbcUrl, null);
        if (StringUtils.isNotBlank(maintenanceJdbcInfo.databaseName())
            && StringUtils.equalsIgnoreCase(jdbcInfo.databaseName(), maintenanceJdbcInfo.databaseName())) {
            throw new ServiceException("Maintenance database must not be the tenant database: " + jdbcInfo.databaseName());
        }
        String username = StringUtils.blankToDefault(initializer.getMaintenanceUsername(), tenant.getUsername());
        String passwordCipher = StringUtils.blankToDefault(initializer.getMaintenancePasswordCipher(), tenant.getPasswordCipher());
        String password = tenantSecretResolver.resolveDatasourcePassword(tenant.getTenantCode(), passwordCipher);
        try {
            if (StringUtils.isNotBlank(tenant.getDriverClassName())) {
                Class.forName(tenant.getDriverClassName());
            }
            tenantDataSourceManager.removeTenant(tenant.getDsKey());
            try (Connection connection = DriverManager.getConnection(maintenanceJdbcUrl, username, password)) {
                dropDatabase(connection, tenant.getDbType(), jdbcInfo.databaseName());
                log.info("Tenant database dropped, tenantCode={}, database={}", tenant.getTenantCode(), jdbcInfo.databaseName());
            }
        } catch (Exception e) {
            throw new ServiceException("Drop tenant database failed: " + jdbcInfo.databaseName(), e);
        }
    }

    private void dropDatabase(Connection connection, String dbType, String databaseName) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            if (isPostgresql(dbType)) {
                statement.execute("select pg_terminate_backend(pid) from pg_stat_activity where datname = '"
                    + escapeSqlLiteral(databaseName) + "' and pid <> pg_backend_pid()");
            }
            statement.execute("DROP DATABASE IF EXISTS " + quoteIdentifier(dbType, databaseName));
        }
    }

    private boolean shouldExecuteScripts(TenantRegistry tenant,
                                         boolean createdDatabase,
                                         DataSource dataSource,
                                         TenantProperties.DatabaseInitializer initializer) {
        if (!initializer.isCreateDatabase() || createdDatabase || initializer.isInitializeExistingDatabase()) {
            return true;
        }
        try {
            int publicTableCount = countTables(dataSource, tenant.getDbType());
            if (publicTableCount == 0) {
                log.info("Tenant database exists but public schema is empty, execute init scripts, tenantCode={}", tenant.getTenantCode());
                return true;
            }
            if (hasInitializedMarkerTables(dataSource, initializer.getInitializedMarkerTables())) {
                log.info("Tenant database already initialized, skip init scripts, tenantCode={}, dsKey={}, publicTableCount={}",
                    tenant.getTenantCode(), tenant.getDsKey(), publicTableCount);
                return false;
            }
            throw new ServiceException("Tenant database already exists and contains tables, but is not recognized as initialized. "
                + "tenantCode=" + tenant.getTenantCode()
                + ", dsKey=" + tenant.getDsKey()
                + ", publicTableCount=" + publicTableCount
                + ". Clean the tenant database, or set tenant.database-initializer.initialize-existing-database=true only when scripts are idempotent.");
        } catch (SQLException e) {
            throw new ServiceException("Check tenant database initialization state failed: " + tenant.getTenantCode(), e);
        }
    }

    private int countTables(DataSource dataSource, String dbType) throws SQLException {
        String sql = isPostgresql(dbType)
            ? "select count(*) from information_schema.tables "
                + "where table_schema = 'public' and table_type = 'BASE TABLE'"
            : "select count(*) from information_schema.tables "
                + "where table_schema = database() and table_type = 'BASE TABLE'";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        }
    }

    private boolean hasInitializedMarkerTables(DataSource dataSource, List<String> markerTables) throws SQLException {
        if (markerTables == null || markerTables.isEmpty()) {
            return false;
        }
        String sql = isCurrentConnectionPostgresql(dataSource)
            ? "select 1 from information_schema.tables "
                + "where table_schema = 'public' and table_type = 'BASE TABLE' and table_name = ?"
            : "select 1 from information_schema.tables "
                + "where table_schema = database() and table_type = 'BASE TABLE' and table_name = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String markerTable : markerTables) {
                if (StringUtils.isBlank(markerTable)) {
                    continue;
                }
                statement.setString(1, markerTable);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean databaseExists(Connection connection, String dbType, String databaseName) throws SQLException {
        String sql = isPostgresql(dbType)
            ? "select 1 from pg_database where datname = ?"
            : "select 1 from information_schema.schemata where schema_name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, databaseName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private void createDatabase(Connection connection,
                                String dbType,
                                String databaseName,
                                TenantProperties.DatabaseInitializer initializer) throws SQLException {
        StringBuilder sql = new StringBuilder("CREATE DATABASE ").append(quoteIdentifier(dbType, databaseName));
        List<String> options = new ArrayList<>();
        if (isPostgresql(dbType)) {
            if (StringUtils.isNotBlank(initializer.getDatabaseOwner())) {
                options.add("OWNER = " + quoteIdentifier(dbType, initializer.getDatabaseOwner()));
            }
            if (StringUtils.isNotBlank(initializer.getDatabaseEncoding())) {
                options.add("ENCODING = '" + escapeSqlLiteral(initializer.getDatabaseEncoding()) + "'");
            }
        } else {
            String charset = StringUtils.blankToDefault(initializer.getDatabaseEncoding(), "utf8mb4");
            options.add("DEFAULT CHARACTER SET " + charset);
            options.add("DEFAULT COLLATE utf8mb4_unicode_ci");
        }
        if (!options.isEmpty()) {
            sql.append(" WITH ").append(String.join(" ", options));
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql.toString());
        }
    }

    private JdbcInfo parseJdbcUrl(String dbType, String jdbcUrl, String maintenanceDatabase) {
        if (isPostgresql(dbType)) {
            return parsePathDatabaseJdbcUrl(dbType, jdbcUrl, maintenanceDatabase, "jdbc:postgresql:", "PostgreSQL");
        }
        if (isMysql(dbType)) {
            return parsePathDatabaseJdbcUrl(dbType, jdbcUrl, maintenanceDatabase, "jdbc:mysql:", "MySQL");
        }
        throw new ServiceException("Tenant database auto creation only supports MySQL/PostgreSQL now: " + dbType);
    }

    private JdbcInfo parsePathDatabaseJdbcUrl(String dbType,
                                              String jdbcUrl,
                                              String maintenanceDatabase,
                                              String prefix,
                                              String displayName) {
        if (StringUtils.isBlank(jdbcUrl) || !jdbcUrl.toLowerCase(Locale.ROOT).startsWith(prefix)) {
            throw new ServiceException("Invalid " + displayName + " JDBC URL: " + jdbcUrl);
        }
        int queryIndex = jdbcUrl.indexOf('?');
        String urlWithoutQuery = queryIndex >= 0 ? jdbcUrl.substring(0, queryIndex) : jdbcUrl;
        String query = queryIndex >= 0 ? jdbcUrl.substring(queryIndex) : "";
        int databaseSeparatorIndex = urlWithoutQuery.lastIndexOf('/');
        if (databaseSeparatorIndex < 0 || databaseSeparatorIndex == urlWithoutQuery.length() - 1) {
            if (StringUtils.isBlank(maintenanceDatabase)) {
                return new JdbcInfo(null, jdbcUrl);
            }
            throw new ServiceException(displayName + " JDBC URL must include database name: " + jdbcUrl);
        }
        String encodedDatabaseName = urlWithoutQuery.substring(databaseSeparatorIndex + 1);
        String databaseName = URLDecoder.decode(encodedDatabaseName, StandardCharsets.UTF_8);
        String maintenanceJdbcUrl = null;
        if (StringUtils.isNotBlank(maintenanceDatabase)) {
            maintenanceJdbcUrl = urlWithoutQuery.substring(0, databaseSeparatorIndex + 1) + maintenanceDatabase + query;
        }
        if (isMysql(dbType) && StringUtils.isBlank(maintenanceDatabase)) {
            maintenanceJdbcUrl = urlWithoutQuery.substring(0, databaseSeparatorIndex + 1) + query;
        }
        return new JdbcInfo(databaseName, maintenanceJdbcUrl);
    }

    private String quoteIdentifier(String dbType, String value) {
        if (isPostgresql(dbType)) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return "`" + value.replace("`", "``") + "`";
    }

    private String escapeSqlLiteral(String value) {
        return value.replace("'", "''");
    }

    private ResourceDatabasePopulator buildPopulator() {
        List<Resource> resources = resolveResources();
        if (resources.isEmpty()) {
            throw new ServiceException("tenant.database-initializer.scripts is empty");
        }
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.setContinueOnError(tenantProperties.getDatabaseInitializer().isContinueOnError());
        populator.setSeparator(tenantProperties.getDatabaseInitializer().getSeparator());
        resources.forEach(populator::addScript);
        return populator;
    }

    private List<Resource> resolveResources() {
        List<Resource> resources = new ArrayList<>();
        for (String location : tenantProperties.getDatabaseInitializer().getScripts()) {
            if (StringUtils.isBlank(location)) {
                continue;
            }
            Resource resource = location.startsWith("classpath:") || location.startsWith("file:")
                ? resourceLoader.getResource(location)
                : new FileSystemResource(location);
            if (!resource.exists()) {
                throw new ServiceException("Tenant init script not found: " + location);
            }
            resources.add(resource);
        }
        return resources;
    }

    private boolean isMysql(String dbType) {
        return StringUtils.equalsAnyIgnoreCase(dbType, "mysql", "mariadb");
    }

    private boolean isPostgresql(String dbType) {
        return StringUtils.equalsAnyIgnoreCase(dbType, "postgresql", "postgres");
    }

    private boolean isCurrentConnectionPostgresql(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return connection.getMetaData().getDatabaseProductName().toLowerCase(Locale.ROOT).contains("postgres");
        }
    }

    private record JdbcInfo(String databaseName, String maintenanceJdbcUrl) {
    }
}
