package org.shivam.config.tenant;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.shivam.exception.DataSourceCreationException;
import org.shivam.model.admin.DatabaseMaster;
import org.shivam.repository.admin.DatabaseMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service("tenantDataSourceManager")
public class TenantDataSourceManagerImpl implements TenantDataSourceManager {

    private final Map<String, DataSource> dataSourceMap = new ConcurrentHashMap<>();
    private final DatabaseMasterRepository databaseMasterRepository;
    private final MessageChannel dataSourceChangedChannel;
    // Configuration properties
    @Value("${tenant.datasource.max-pool-size:10}")
    private int maxPoolSize;
    @Value("${tenant.datasource.min-idle:2}")
    private int minIdle;
    @Value("${tenant.datasource.idle-timeout:30000}")
    private long idleTimeout;
    @Value("${tenant.datasource.connection-timeout:5000}")
    private long connectionTimeout;
    @Value("${tenant.datasource.validation-timeout:3000}")
    private long validationTimeout;
    @Value("${tenant.datasource.max-lifetime:1800000}")
    private long maxLifetime;

    @Autowired
    public TenantDataSourceManagerImpl(final DatabaseMasterRepository databaseMasterRepository,
                                       @Qualifier("adminDataSource") final DataSource defaultDataSource,
                                       @Qualifier("dataSourceChangedChannel")
                                       final MessageChannel dataSourceChangedChannel) {
        this.databaseMasterRepository = databaseMasterRepository;
        this.dataSourceChangedChannel = dataSourceChangedChannel;
        this.dataSourceMap.put("default", defaultDataSource);
    }

    /**
     * Loads all tenant configurations from the admin repository at startup.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeTenantManager() {
        log.info("Initializing tenant datasource manager");
        this.loadAllTenants();
    }

    /**
     * Loads all tenant configurations.
     */
    @Transactional(readOnly = true, transactionManager = "adminTransactionManager")
    public void loadAllTenants() {
        log.info("Loading tenant configurations from the admin database");
        final List<DatabaseMaster> tenants = this.databaseMasterRepository.findAllActiveTenants();

        if (tenants.isEmpty()) {
            log.info("No active tenants found to load");
            return;
        }

        log.info("Found {} active tenant configurations to load", tenants.size());
        boolean changes = false;

        for (DatabaseMaster databaseMaster : tenants) {
            final String tenantId = databaseMaster.getTenantId();

            final DataSource existingDs = this.dataSourceMap.computeIfAbsent(tenantId, key -> {
                try {
                    log.debug("Loading tenant datasource: {}", key);
                    final DataSource ds = this.createDataSource(databaseMaster);
                    log.info("Added datasource for tenant: {}", key);
                    return ds;
                } catch (Exception e) {
                    log.error("Failed to create datasource for tenant: {}", key, e);
                    return null; // continue for other tenants
                }
            });

            if (existingDs != null && !changes) changes = true;
        }

        if (changes) this.notifyDataSourceChanged();

        log.info("Finished loading tenant datasource configurations");
    }

    /**
     * Adds a new tenant data source.
     *
     * @param dbConfig the tenant configuration data
     */
    @Override
    public void addTenant(@NonNull final DatabaseMaster dbConfig) {
        final String tenantId = dbConfig.getTenantId();
        log.info("Adding tenant datasource: {}", tenantId);

        final AtomicBoolean created = new AtomicBoolean(false);

        this.dataSourceMap.computeIfAbsent(tenantId, key -> {
            try {
                final DataSource newDataSource = this.createDataSource(dbConfig);
                created.set(true);
                log.info("Added tenant datasource: {}", key);
                return newDataSource;
            } catch (Exception e) {
                log.error("Failed to create datasource for tenant {}", key, e);
                throw new DataSourceCreationException("Could not create DataSource for tenant: " + key, e);
            }
        });

        if (created.get()) {
            this.notifyDataSourceChanged();
        } else {
            log.debug("Datasource for tenant {} already exists, skipping add.", tenantId);
        }
    }

    /**
     * Adds all tenants in bulk. Skips existing ones
     *
     * @param dbConfigs list of tenant configuration entries
     */
    @Override
    public void addAllTenants(@NonNull final List<DatabaseMaster> dbConfigs) {
        if (dbConfigs.isEmpty()) {
            log.warn("No tenant configurations provided for bulk addition");
            return;
        }

        boolean added = false;

        for (DatabaseMaster dbConfig : dbConfigs) {
            final String tenantId = dbConfig.getTenantId();
            if (!StringUtils.hasText(tenantId)) {
                log.warn("Skipping tenant with empty ID: {}", dbConfig);
                continue;
            }

            // Try to add if absent
            DataSource existing = this.dataSourceMap.computeIfAbsent(tenantId, key -> {
                try {
                    log.info("Creating datasource for tenant: {}", key);
                    return createDataSource(dbConfig);
                } catch (Exception e) {
                    log.error("Failed to create datasource for tenant: {}", key, e);
                    return null;
                }
            });

            if (existing == null) {
                log.warn("Datasource creation failed for tenant {}, skipping notify", tenantId);
            } else {
                added = true;
            }
        }

        if (added) {
            notifyDataSourceChanged();
            log.info("Finished bulk tenant datasource registration");
        } else {
            log.warn("No new tenant datasources were added in bulk registration");
        }
    }

    /**
     * Updates an existing tenant data source.
     *
     * @param dbConfig the tenant configuration data
     */
    @Override
    public void updateTenant(@NonNull final DatabaseMaster dbConfig) {
        final String tenantId = dbConfig.getTenantId();
        log.info("Updating tenant datasource: {}", tenantId);

        // Create new datasource first to avoid errors after removing the old one
        DataSource newDataSource;
        try {
            newDataSource = this.createDataSource(dbConfig);
        } catch (Exception e) {
            log.error("Failed to create new datasource for tenant {}", tenantId, e);
            throw new DataSourceCreationException("Could not create new DataSource for tenant: " + tenantId, e);
        }

        final AtomicBoolean updated = new AtomicBoolean(false);

        this.dataSourceMap.compute(tenantId, (id, existingDs) -> {
            if (existingDs != null) {
                this.closeDataSourceSafely(existingDs);
                log.info("Replaced existing datasource for tenant: {}", id);
            } else {
                log.info("Added new datasource for tenant {} during update operation", id);
            }
            updated.set(true);
            return newDataSource;
        });

        if (updated.get()) {
            this.notifyDataSourceChanged();
            log.info("Finished update operation for tenant datasource: {}", tenantId);
        }
    }

    /**
     * Removes a tenant data source.
     *
     * @param tenantId the tenant identifier
     */
    @Override
    public void removeTenant(@NonNull final String tenantId) {
        if (!StringUtils.hasText(tenantId)) throw new IllegalArgumentException("Tenant ID cannot be null or empty");

        if ("default".equals(tenantId)) {
            log.warn("Attempted to remove default datasource, operation ignored");
            return;
        }

        log.info("Removing tenant datasource: {}", tenantId);

        final DataSource ds = this.dataSourceMap.remove(tenantId);
        if (ds != null) {
            closeDataSourceSafely(ds);
            notifyDataSourceChanged();
            log.info("Removed tenant datasource: {}", tenantId);
        } else {
            log.debug("No datasource found for tenant {} to remove.", tenantId);
        }
    }

    /**
     * Safely closes a datasource
     */
    private void closeDataSourceSafely(@NonNull final DataSource dataSource) {
        try {
            if (dataSource instanceof AutoCloseable autocloseable) {
                autocloseable.close();
                log.debug("Successfully closed datasource");
            }
        } catch (Exception e) {
            log.error("Error closing datasource", e);
        }
    }

    /**
     * Retrieves the data source for the specified tenant.
     *
     * @param tenantId the tenant identifier
     * @return the tenant's DataSource
     */
    @Override
    @Transactional(readOnly = true)
    public DataSource getDataSource(@NonNull final String tenantId) {
        if (!StringUtils.hasText(tenantId)) throw new IllegalArgumentException("Tenant ID cannot be null or empty");

        final AtomicReference<DataSource> createdRef = new AtomicReference<>();

        final DataSource ds = this.dataSourceMap.computeIfAbsent(tenantId, (id) -> {
            log.info("DataSource for tenant {} not found in cache. Attempting to load.", id);

            final DatabaseMaster dbConfig = this.databaseMasterRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Tenant not found: " + id));

            try {
                final DataSource newDs = createDataSource(dbConfig);
                log.info("Created datasource for tenant: {}", id);
                createdRef.set(newDs);
                return newDs;
            } catch (Exception e) {
                log.error("Failed to create datasource for tenant {}", id, e);
                throw new RuntimeException("Could not create datasource for tenant: " + id, e);
            }
        });

        if (createdRef.get() != null) {
            this.notifyDataSourceChanged();
        }

        return ds;
    }

    /**
     * Returns a snapshot of all tenant data sources.
     *
     * @return a map of tenant IDs to DataSource instances
     */
    public Map<String, DataSource> getAllDataSources() {
        return Map.copyOf(this.dataSourceMap);
    }

    /**
     * Returns the list of all tenant IDs
     *
     * @return list of tenant IDs
     */
    public List<String> getAllTenantIds() {
        return new ArrayList<>(this.dataSourceMap.keySet());
    }

    /**
     * Factory method for creating a DataSource from tenant configuration.
     *
     * @param dbConfig the tenant configuration data
     * @return a new validated DataSource instance
     */
    private DataSource createDataSource(@NonNull final DatabaseMaster dbConfig) {
        final String tenantId = dbConfig.getTenantId();
        log.debug("Creating datasource for tenant: {}", tenantId);

        final HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbConfig.getDatabaseUrl());
        config.setUsername(dbConfig.getUsername());
        config.setPassword(dbConfig.getPassword());
        config.setDriverClassName(dbConfig.getDriverClassName());

        // Pool configuration
        config.setPoolName("HikariPool-" + tenantId);
        config.setMaximumPoolSize(maxPoolSize);
        config.setMinimumIdle(minIdle);
        config.setIdleTimeout(idleTimeout);
        config.setConnectionTimeout(connectionTimeout);
        config.setValidationTimeout(validationTimeout);
        config.setMaxLifetime(maxLifetime);

        // Connection test
        config.setConnectionTestQuery("SELECT 1");

        // HikariDataSource must be closed if anything goes wrong
        HikariDataSource dataSource = null;
        try {
            dataSource = new HikariDataSource(config);
            validateDataSource(dataSource, tenantId);
            log.info("Created and validated DataSource for tenant {} (Type: {})", tenantId, dbConfig.getDatabaseType());
            return dataSource;
        } catch (Exception e) {
            closeDataSourceSafely(dataSource);
            log.error("Failed to create DataSource for tenant: {}", tenantId, e);
            throw new DataSourceCreationException("Could not create DataSource for tenant: " + tenantId, e);
        }
    }

    /**
     * Validates a datasource by attempting to get a connection.
     */
    private void validateDataSource(@NonNull final DataSource dataSource, @NonNull final String tenantId) {
        try (final Connection conn = dataSource.getConnection()) {
            if (!conn.isValid(2)) {
                throw new SQLException("Connection validation failed for tenant: " + tenantId);
            }
        } catch (SQLException e) {
            throw new DataSourceCreationException("Failed to validate connection for tenant: " + tenantId, e);
        }
    }

    /**
     * Sends notification about data source changes using Spring Integration.
     */
    private void notifyDataSourceChanged() {
        final Map<String, DataSource> snapshot = Map.copyOf(this.dataSourceMap);

        log.info("Publishing data source change event with {} sources", snapshot.size());

        Message<Map<String, DataSource>> message = MessageBuilder
                .withPayload(snapshot)
                .setHeader("eventType", "DATA_SOURCE_CHANGED")
                .setHeader("sourceClass", this.getClass().getSimpleName())
                .build();

        try {
            boolean sent = dataSourceChangedChannel.send(message, 10000); // 10-second timeout

            if (sent) {
                log.info("Successfully published data source change event");
            } else {
                log.warn("Failed to publish data source change event - timeout occurred");
            }
        } catch (Exception e) {
            log.error("Error sending data source change event", e);
        }
    }

    /**
     * Cleans up all data sources when the application shuts down.
     */
    @PreDestroy
    public void destroy() {
        log.info("Shutting down TenantDataSourceManager. Closing all data sources.");

        final List<Map.Entry<String, DataSource>> entries = new ArrayList<>(this.dataSourceMap.entrySet());

        for (Map.Entry<String, DataSource> entry : entries) {
            final String tenantId = entry.getKey();
            if (!"default".equals(tenantId)) {  // Skip default if managed externally
                try {
                    log.debug("Closing datasource for tenant: {}", tenantId);
                    final DataSource ds = entry.getValue();

                    this.dataSourceMap.remove(tenantId, ds);

                    this.closeDataSourceSafely(ds);
                } catch (Exception e) {
                    log.error("Error closing datasource for tenant {} during shutdown", tenantId, e);
                }
            }
        }

        log.info("All tenant data sources have been closed.");
    }
}