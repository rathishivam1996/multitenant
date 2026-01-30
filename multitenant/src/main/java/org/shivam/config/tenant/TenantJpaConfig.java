package org.shivam.config.tenant;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.config.BootstrapMode;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@EnableJpaRepositories(basePackages = "org.shivam.repository.tenant",
        // match the name of your FactoryBean<EMF> proxy
        entityManagerFactoryRef = "tenantEntityManagerFactory",
        transactionManagerRef = "tenantTransactionManager",
        bootstrapMode = BootstrapMode.LAZY
)
@Primary
public class TenantJpaConfig {

    /**
     * Expose your proxy (which implements FactoryBean<EntityManagerFactory>)
     * under the name 'tenantEntityManagerFactory'.
     */
    @Bean(name = "tenantEntityManagerFactory")
    @Primary
    public FactoryBean<EntityManagerFactory> tenantEntityManagerFactoryProxy(
            @Qualifier("routingEntityManagerFactoryProxy") RoutingEntityManagerFactoryProxy proxy) {
        return proxy;
    }

    /**
     * Tenant-aware transaction manager, delegating to whichever EMF the proxy returns.
     */
    @Bean(name = "tenantTransactionManager")
    @Primary
    public PlatformTransactionManager tenantTransactionManager(
            @Qualifier("tenantEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    /**
     * Convenient TransactionTemplate for programmatic transactions.
     */
    @Bean(name = "tenantTransactionTemplate")
    @Primary
    public TransactionTemplate tenantTransactionTemplate(
            @Qualifier("tenantTransactionManager") PlatformTransactionManager tm) {
        return new TransactionTemplate(tm);
    }
}