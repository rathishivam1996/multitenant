//package org.shivam.config.tenant;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.integration.annotation.ServiceActivator;
//import org.springframework.stereotype.Component;
//
//import javax.sql.DataSource;
//import java.util.Map;
//
//@Slf4j
//@Component
//public class DataSourceChangeHandler {
//
//    @ServiceActivator(inputChannel = "dataSourceChangedChannel")
//    public void handleDataSourceChange(Map<String, DataSource> updatedDataSources) {
//        log.info("DataSourceChangeHandler received data source change notification: {} sources updated",
//                updatedDataSources.size());
//
//        updatedDataSources.keySet().forEach(tenantId -> {
//            log.debug("Handler processing updated data source for tenant: {}", tenantId);
//        });
//
//        log.info("DataSourceChangeHandler finished processing notification.");
//    }
//}