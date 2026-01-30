package org.shivam.config.tenant;

import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.metamodel.Metamodel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * A proxy implementation of EntityManagerFactory that routes operations to the
 * appropriate tenant-specific EntityManagerFactory based on the current tenant context.
 * <p>
 * This proxy allows Spring Data JPA repositories to work with multiple tenant databases
 * while still using the standard @Repository and @PersistenceContext annotations.
 * <p>
 * By implementing FactoryBean<EntityManagerFactory>, we control how Spring instantiates
 * this bean and how it's provided to other components.
 * <p>
 * By implementing InitializingBean and DisposableBean, we hook into Spring's bean lifecycle
 * to properly initialize and clean up resources.
 */
@Slf4j
@Component("routingEntityManagerFactoryProxy")
public class RoutingEntityManagerFactoryProxy
        implements FactoryBean<EntityManagerFactory>, InitializingBean, DisposableBean, EntityManagerFactory {

    private final TenantEntityManagerFactoryManager emfManager;
    @SuppressWarnings("unused")
    private final EntityManagerFactory defaultEntityManagerFactory;

    @Autowired
    public RoutingEntityManagerFactoryProxy(@NonNull final TenantEntityManagerFactoryManager emfManager,
                                            @Qualifier("adminEntityManagerFactory")
                                            EntityManagerFactory defaultEntityManagerFactory) {
        this.defaultEntityManagerFactory = defaultEntityManagerFactory;
        this.emfManager = emfManager;
    }

    // --- FactoryBean<EntityManagerFactory> implementation ---
    @Override
    public EntityManagerFactory getObject() throws Exception {
        log.debug("FactoryBean getObject() called for RoutingEntityManagerFactoryProxy. Returning self.");
        return this;
    }

    @Override
    public Class<?> getObjectType() {
        return EntityManagerFactory.class;
    }

    @Override
    public boolean isSingleton() {
        return FactoryBean.super.isSingleton();
    }

    // ---  InitializingBean implementation ---

    @Override
    public void afterPropertiesSet() {
        log.info("RoutingEntityManagerFactoryProxy afterPropertiesSet() called.");
    }

    @Override
    public void destroy() throws Exception {
        log.info("RoutingEntityManagerFactoryProxy destroy() called.");
    }

    // --- Helper methods ---

    /**
     * Gets the current tenant-specific EntityManagerFactory.
     * This is the core routing logic that delegates to the appropriate factory.
     *
     * @return The EntityManagerFactory for the current tenant
     * @throws IllegalStateException if no tenant context is set
     */
    protected EntityManagerFactory getCurrentEntityManagerFactory() {
        String tenantId = TenantContext.getCurrentTenantId();
        if (tenantId == null) {
            log.error("No tenant context found when accessing EntityManagerFactory");
            throw new IllegalStateException("No tenant context found when accessing EntityManagerFactory");
//            return defaultEntityManagerFactory;
        }
        log.debug("Routing to EntityManagerFactory for tenant: {}", tenantId);
        return emfManager.getEntityManagerFactory(tenantId);
    }

    // --- Implementation of EntityManagerFactory Interface ---

    @Override
    public EntityManager createEntityManager() {
        log.debug("Creating EntityManager with properties for current tenant");
        return getCurrentEntityManagerFactory().createEntityManager();

    }

    @Override
    public EntityManager createEntityManager(Map map) {
        log.debug("Creating EntityManager for current tenant");
        return getCurrentEntityManagerFactory().createEntityManager(map);
    }

    @Override
    public EntityManager createEntityManager(SynchronizationType synchronizationType) {
        log.debug("Creating EntityManager with SynchronizationType for current tenant");
        return getCurrentEntityManagerFactory().createEntityManager(synchronizationType);
    }

    @Override
    public EntityManager createEntityManager(SynchronizationType synchronizationType, Map map) {
        log.debug("Creating EntityManager with SynchronizationType and properties for current tenant");
        return getCurrentEntityManagerFactory().createEntityManager(synchronizationType, map);
    }

    @Override
    public CriteriaBuilder getCriteriaBuilder() {
        return getCurrentEntityManagerFactory().getCriteriaBuilder();
    }

    @Override
    public Metamodel getMetamodel() {
        return getCurrentEntityManagerFactory().getMetamodel();
    }

    @Override
    public boolean isOpen() {
        // The proxy itself is always "open" even if individual EMFs may be closed
        return true;
    }

    @Override
    public void close() {
        log.debug("close() called on proxy - ignoring as this is managed by TenantEntityManagerFactoryManager");
    }

    @Override
    public Map<String, Object> getProperties() {
        return getCurrentEntityManagerFactory().getProperties();
    }

    @Override
    public Cache getCache() {
        return getCurrentEntityManagerFactory().getCache();
    }

    @Override
    public PersistenceUnitUtil getPersistenceUnitUtil() {
        return getCurrentEntityManagerFactory().getPersistenceUnitUtil();
    }

    @Override
    public void addNamedQuery(String name, Query query) {
        getCurrentEntityManagerFactory().addNamedQuery(name, query);
    }

    @Override
    public <T> T unwrap(Class<T> cls) {
        return getCurrentEntityManagerFactory().unwrap(cls);
    }

    @Override
    public <T> void addNamedEntityGraph(String graphName, EntityGraph<T> entityGraph) {
        getCurrentEntityManagerFactory().addNamedEntityGraph(graphName, entityGraph);

    }

}