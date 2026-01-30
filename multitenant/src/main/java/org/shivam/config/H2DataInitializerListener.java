package org.shivam.config;//package com.shivam.redis.listener;
//
//import com.shivam.redis.admin.model.DatabaseMaster;
//import com.shivam.redis.admin.repository.DatabaseMasterRepository;
//import com.shivam.redis.tenant.service.TenantDataSourceManager;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.context.event.ApplicationReadyEvent;
//import org.springframework.context.ApplicationListener;
//import org.springframework.lang.NonNull;
//
//@Slf4j
//public class H2DataInitializerListener implements ApplicationListener<ApplicationReadyEvent> {
//    private final DatabaseMasterRepository databaseMasterRepository;
//    private final TenantDataSourceManager tenantDataSourceManager;
//
//    @Autowired
//    public H2DataInitializerListener(DatabaseMasterRepository databaseMasterRepository,
//                                     TenantDataSourceManager tenantDataSourceManager) {
//        this.databaseMasterRepository = databaseMasterRepository;
//        this.tenantDataSourceManager = tenantDataSourceManager;
//    }
//
//    @Override
//    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
//        this.initializeData();
//        tenantDataSourceManager.loadAllTenants();
//    }
//
//    private void initializeData() {
//        if (databaseMasterRepository.count() == 0) {
//            DatabaseMaster tenant1 = new DatabaseMaster();
//            tenant1.setTenantId("tenant1");
//            tenant1.setDatabaseUrl("jdbc:postgresql://172.29.57.242:5432/ePay_Dev");
//            tenant1.setUsername("DEV_APP");
//            tenant1.setPassword("Devapp123");
//            tenant1.setDriverClassName("org.postgresql.Driver");
//
//            DatabaseMaster tenant2 = new DatabaseMaster();
//            tenant2.setTenantId("tenant2");
//            tenant2.setDatabaseUrl("jdbc:postgresql://172.29.57.242:5432/ePay_SIT");
//            tenant2.setUsername("DEV_APP");
//            tenant2.setPassword("Devapp123");
//            tenant2.setDriverClassName("org.postgresql.Driver");
//
//            databaseMasterRepository.save(tenant1);
//            databaseMasterRepository.save(tenant2);
//
//            log.info("DatabaseMaster data initialized programmatically.");
//        } else {
//            log.info(
//                    "DatabaseMaster data already initialized. Skipping programmatic initialization.");
//        }
//    }
//}
