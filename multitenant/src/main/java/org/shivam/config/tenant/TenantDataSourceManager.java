package org.shivam.config.tenant;

import org.shivam.model.admin.DatabaseMaster;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

public interface TenantDataSourceManager {

    void loadAllTenants();

    /**
     * Adds a new tenant data source based on the provided configuration.
     *
     * @param dbConfig the tenant configuration data
     */
    void addTenant(DatabaseMaster dbConfig);

    /**
     * Adds multiple tenant configurations in bulk. Skips existing ones.
     *
     * @param dbConfigs list of tenant configuration entries
     */
    void addAllTenants(List<DatabaseMaster> dbConfigs);


    /**
     * Updates an existing tenant data source based on the provided configuration.
     *
     * @param dbConfig the tenant configuration data
     */
    void updateTenant(DatabaseMaster dbConfig);

    /**
     * Removes a tenant data source identified by the tenant ID.
     *
     * @param tenantId the tenant identifier
     */
    void removeTenant(String tenantId);

    /**
     * Retrieves the data source for the specified tenant.
     * Creates and caches the DataSource if it doesn't exist.
     *
     * @param tenantId the tenant identifier
     * @return the tenant's DataSource
     * @throws RuntimeException if the tenant is not found or is inactive
     */
    DataSource getDataSource(String tenantId);

    /**
     * Returns a snapshot of all currently managed tenant data sources.
     *
     * @return a map of tenant IDs to DataSource instances
     */
    Map<String, DataSource> getAllDataSources();

    /**
     * Returns the list of all tenant IDs currently managed.
     *
     * @return list of tenant IDs
     */
    List<String> getAllTenantIds();


    /**
     * Triggers a reload of all active tenant configurations from the admin database
     * and updates the DataSource cache accordingly. This also notifies listeners
     * via the configured messaging channel.
     void reloadAllTenantsFromDatabase();
     */
}