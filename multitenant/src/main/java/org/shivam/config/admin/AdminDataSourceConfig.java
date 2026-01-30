package org.shivam.config.admin;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.Properties;

//@PropertySource("classpath:application.yaml")
@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "org.shivam.repository.admin",
        entityManagerFactoryRef = "adminEntityManagerFactory",
        transactionManagerRef = "adminTransactionManager"
)
@PropertySource("classpath:application.yaml")
public class AdminDataSourceConfig {

    @Bean(name = "adminEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean adminEntityManagerFactory(
            @Qualifier("adminDataSource") DataSource adminDataSource,
            JpaProperties jpaProperties) {
        LocalContainerEntityManagerFactoryBean factoryBean = new LocalContainerEntityManagerFactoryBean();
        factoryBean.setDataSource(adminDataSource);
        factoryBean.setPackagesToScan("org.shivam.model.admin");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        factoryBean.setJpaVendorAdapter(vendorAdapter);

        Properties properties = new Properties();
        properties.putAll(jpaProperties.getProperties());
        factoryBean.setJpaProperties(properties);
        return factoryBean;
    }

    @Bean(name = "adminTransactionManager")
    public PlatformTransactionManager adminTransactionManager(
            @Qualifier("adminEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean(name = "adminTransactionTemplate")
    public TransactionTemplate adminTransactionTemplate(
            @Qualifier("adminTransactionManager") PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }

    @Bean(name = "adminDataSourceProperties")
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties adminDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "adminJpaProperties")
    @ConfigurationProperties("spring.jpa")
    public JpaProperties adminJpaProperties() {
        JpaProperties jpaProperties = new JpaProperties();
        // jpaProperties.getProperties().put("hibernate.hbm2ddl.auto", "create-drop");
        return jpaProperties;
    }

    @Bean(name = "adminDataSource")
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource adminDataSource(
            @Qualifier("adminDataSourceProperties") DataSourceProperties adminDataSourceProperties) {
        return adminDataSourceProperties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
        // return DataSourceBuilder.create().build();
    }
}
