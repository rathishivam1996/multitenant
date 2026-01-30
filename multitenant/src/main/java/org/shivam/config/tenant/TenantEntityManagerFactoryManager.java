package org.shivam.config.tenant;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.cfg.AvailableSettings;
import org.shivam.dto.generic.ErrorDTO;
import org.shivam.exception.ResourceNotFoundException;
import org.shivam.model.admin.DatabaseMaster;
import org.shivam.repository.admin.DatabaseMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.context.annotation.DependsOn;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

// @Order(3)
@Slf4j
@Component
@DependsOn(value = "tenantDataSourceManager")
public class TenantEntityManagerFactoryManager {

    private final Map<String, EntityManagerFactory> emfCache = new ConcurrentHashMap<>();

    private final TenantDataSourceManager tenantDataSourceManager;
    private final JpaVendorAdapter jpaVendorAdapter;
    private final JpaProperties jpaProperties;
    private final DatabaseMasterRepository databaseMasterRepository;

    private final EntityManagerFactory adminEntityManagerFactory;

    private final ReentrantLock cacheLock = new ReentrantLock(); // Add a lock to control access to the cache

    @Autowired
    public TenantEntityManagerFactoryManager(final TenantDataSourceManager tenantDataSourceManager,
                                             final JpaVendorAdapter jpaVendorAdapter,
                                             @Qualifier("adminJpaProperties") final JpaProperties jpaProperties,
                                             final DatabaseMasterRepository databaseMasterRepository,
                                             @Qualifier(value = "adminEntityManagerFactory")
                                             final EntityManagerFactory adminEntityManagerFactory) {
        this.tenantDataSourceManager = tenantDataSourceManager;
        this.databaseMasterRepository = databaseMasterRepository;
        this.jpaVendorAdapter = jpaVendorAdapter;
        this.jpaProperties = jpaProperties;
        this.adminEntityManagerFactory = adminEntityManagerFactory;
    }

    @PostConstruct
    public void initializeTenantEntityManagerFactoryManager() {
        log.info("Initializing tenant datasource manager");
    }

    /**
     * Retrieves the EntityManagerFactory for the given tenant ID.
     * If not found in cache, attempt to create and cache it.
     *
     * @param tenantId The ID of the tenant.
     * @return The EntityManagerFactory for the tenant.
     * @throws RuntimeException if the tenant configuration is not found or inactive.
     */
    public EntityManagerFactory getEntityManagerFactory(@NonNull final String tenantId) {

        return this.emfCache.computeIfAbsent(tenantId, id -> {
            if ("default".equals(id)) {
                log.debug("Returning default/admin EntityManagerFactory.");
                return adminEntityManagerFactory;
            }

            final DatabaseMaster databaseMaster = this.databaseMasterRepository.findActiveByTenantId(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Active DatabaseMaster not found with tenantId: " + tenantId,
                            List.of(ErrorDTO.of("tenantId", tenantId))));

            final DataSource tenantDataSource = this.tenantDataSourceManager.getDataSource(tenantId);
            if (tenantDataSource == null)
                throw new ResourceNotFoundException("Could not obtain DataSource for tenantId: " + tenantId,
                        List.of(ErrorDTO.of("tenantId", tenantId)));

            final EntityManagerFactory emf = this.createEntityManagerFactory(tenantId, tenantDataSource,
                    databaseMaster);
            log.info("Successfully created and cached EntityManagerFactory for tenant: {}", tenantId);
            return emf;
        });
    }

    /**
     * Removes and closes the EntityManagerFactory for a given tenant.
     * Called when a tenant is removed or updated.
     *
     * @param tenantId The ID of the tenant to remove EMF for.
     */
    public void removeEntityManagerFactory(@NonNull final String tenantId) {
        if ("default".equals(tenantId)) {
            log.warn("Attempted to remove default/admin EntityManagerFactory.");
            return;
        }

        cacheLock.lock();
        try {
            EntityManagerFactory emf = this.emfCache.remove(tenantId);

            if (emf != null) {
                log.info("Closing EntityManagerFactory for tenant: {}", tenantId);
                emf.close();
                log.info("EntityManagerFactory closed and removed from cache for tenant: {}", tenantId);
            } else {
                log.debug("No EntityManagerFactory found in cache for tenant {} to remove.", tenantId);
            }
        } finally {
            cacheLock.unlock();
        }
    }

    private EntityManagerFactory createEntityManagerFactory(@NonNull final String tenantId, final DataSource dataSource,
                                                            @NonNull final DatabaseMaster databaseMaster) {
        LocalContainerEntityManagerFactoryBean factoryBean = null;
        try {
            factoryBean = new LocalContainerEntityManagerFactoryBean();
            factoryBean.setDataSource(dataSource);
            factoryBean.setJpaVendorAdapter(this.jpaVendorAdapter);
            factoryBean.setPackagesToScan("org.shivam.model.tenant");
            factoryBean.setPersistenceUnitName(tenantId + "_persistence_unit");

            Properties jpaProperties = new Properties();
            jpaProperties.putAll(this.jpaProperties.getProperties());

            if (StringUtils.hasText(databaseMaster.getHibernateDialect())) {
                jpaProperties.put(AvailableSettings.DIALECT, databaseMaster.getHibernateDialect());
                log.debug("Set Hibernate dialect for tenant {}: {}", tenantId, databaseMaster.getHibernateDialect());
            } else {
                // The base jpaProperties should ideally provide a default or rely on Hibernate's inference
                log.warn(
                        "DatabaseMaster config for tenant {} is missing hibernateDialect. Using default from the base jpaProperties or Hibernate's inference.",
                        tenantId);
            }

            if (StringUtils.hasText(databaseMaster.getSchemaName())) {
                jpaProperties.put(AvailableSettings.DEFAULT_SCHEMA, databaseMaster.getSchemaName());
                log.debug("Set default schema for tenant {}: {}", tenantId, databaseMaster.getSchemaName());
            } else {
                log.warn(
                        "DatabaseMaster config for tenant {} is missing schemaName. Using default from the base jpaProperties or Hibernate's inference.",
                        tenantId);
            }
            Map<String, String> otherJpaProperties = databaseMaster.getOtherJpaProperties();
            if (otherJpaProperties != null && !otherJpaProperties.isEmpty()) {
                otherJpaProperties.forEach((key, value) -> {
                    jpaProperties.setProperty(key, value);
                    log.debug("Set custom JPA property for tenant {}: {}={}", tenantId, key, value);
                });
            }
            // Override any DDL_AUTO setting
            jpaProperties.setProperty(AvailableSettings.HBM2DDL_AUTO, "none");

            factoryBean.setJpaProperties(jpaProperties);

            // trigger creation of emf, validation all configs and initialization
            factoryBean.afterPropertiesSet();

            // get the actual singleton EntityManagerFactory object
            EntityManagerFactory emf = factoryBean.getObject();
            if (emf == null) {
                throw new IllegalStateException("Failed to create EntityManagerFactory for tenant: " + tenantId);
            }

            log.info("EntityManagerFactory created for tenant: {}", tenantId);
            return emf;
        } finally {
//            if (factoryBean instanceof DisposableBean disposable) {
//                try {
//                    disposable.destroy();
//                } catch (Exception e) {
//                    log.warn("Error closing LocalContainerEntityManagerFactoryBean for tenant: {}", tenantId, e);
//                }
//            }
        }

    }

    /**
     * Provides access to the cached EntityManagerFactory instances.
     * Use with caution, primarily for monitoring or administrative tasks.
     *
     * @return A snapshot of the current EMF cache.
     */
    public Map<String, EntityManagerFactory> getAllEntityManagerFactories() {
        return Collections.unmodifiableMap(emfCache);
    }

    @ServiceActivator(inputChannel = "dataSourceChangedChannel")
    public void onDataSourceChanged(Message<Map<String, DataSource>> message) {
        log.info(
                "TenantEntityManagerFactoryManager received DataSource change notification. Reinitializing all tenant EMFs.");

        Map<String, DataSource> updatedDataSources = message.getPayload();

        cacheLock.lock();
        try {
            Set<String> currentTenantIds = new HashSet<>(emfCache.keySet());
            currentTenantIds.remove("default"); // admin EntityManagerFactory id managed by spring application container

            currentTenantIds.forEach(this::removeEntityManagerFactory);
            log.debug("Removed and closed {} existing tenant EMFs.", currentTenantIds.size());

            updatedDataSources.keySet()
                    .stream()
                    .filter((tenantId) -> !tenantId.equals("default"))
                    .forEach((tenantId) -> {
                        try {
                            @SuppressWarnings("unused") EntityManagerFactory emf = this.getEntityManagerFactory(
                                    tenantId);
                            log.debug("Initialized EMF for tenant {} based on updated DataSource.", tenantId);

                        } catch (Exception e) {
                            log.error("Failed to initialize EMF for tenant {} during DataSource change notification.",
                                    tenantId, e);
                        }
                    });
        } finally {
            cacheLock.unlock();
        }
        log.info("Tenant EMF reinitialization complete based on updated DataSource map ({} active tenants).",
                updatedDataSources.size() - (updatedDataSources.containsKey("default") ? 1 : 0));
    }

    /**
     * Cleans up all cached tenant EntityManagerFactory instances when the application context shuts down.
     */
    @PreDestroy
    public void destroy() {
        log.info("Shutting down TenantEntityManagerFactoryManager. Closing all cached tenant EntityManagerFactories.");
        emfCache.keySet()
                .stream()
                .filter(tenantId -> !"default".equals(tenantId))
                .forEach(this::removeEntityManagerFactory);
        log.info("All tenant EntityManagerFactories have been closed.");
        // notificationDelegate.removeListener(this);
        log.info("Unregistered TenantEntityManagerFactoryManager from DataSourceNotificationDelegate.");
    }
}