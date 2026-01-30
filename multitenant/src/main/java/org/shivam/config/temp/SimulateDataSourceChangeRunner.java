//package org.shivam.config.tenant;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import javax.sql.DataSource;
//import java.util.HashMap;
//import java.util.Map;
//
//@Slf4j
//@Component // Marks this class as a Spring bean
//public class SimulateDataSourceChangeRunner implements CommandLineRunner {
//
//    private final TenantDataSourceManager tenantDataSourceManager;
//
//    @Autowired
//    public SimulateDataSourceChangeRunner(TenantDataSourceManager tenantDataSourceManager) {
//        this.tenantDataSourceManager = tenantDataSourceManager;
//    }
//
//    /**
//     * This method is executed automatically by Spring Boot after the application context is loaded.
//     *
//     * @param args command line arguments
//     * @throws Exception if an error occurs during execution
//     */
//    @Override
//    public void run(String... args) throws Exception {
//        log.info("CommandLineRunner started. Calling simulateDataSourceChange...");
//
//        // Create a sample map of data sources to simulate a change.
//        // In a real scenario, this map would contain actual DataSource objects
//        // representing the updated tenant data sources.
//        Map<String, DataSource> sampleDataSources = new HashMap<>();
//        // Add placeholder data - replace with actual DataSource objects if needed for testing
//        sampleDataSources.put("tenant1", null); // Replace null with a DataSource object
//        sampleDataSources.put("tenant2", null); // Replace null with a DataSource object
//
//        // Call the method to simulate the data source change event
//        tenantDataSourceManager.simulateDataSourceChange(sampleDataSources);
//
//        log.info("CommandLineRunner finished.");
//    }
//}