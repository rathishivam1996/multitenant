//package org.shivam.config.tenant;
//
//import jakarta.annotation.PostConstruct;
//import lombok.extern.slf4j.Slf4j;
//import org.shivam.model.tenant.StartupMessage;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.integration.support.MessageBuilder;
//import org.springframework.messaging.MessageChannel;
//import org.springframework.stereotype.Component;
//
//import java.net.InetAddress;
//import java.net.UnknownHostException;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Properties;
//
//@Slf4j
//@Component
//public class DataSourceChangedEventProducer {
//
//    private final MessageChannel startupEventChannel;
//
//    @Value("${spring.application.name:unknown-application}")
//    private String applicationName;
//
//    @Value("${application.instance.id:unknown-instance}")
//    private String instanceId;
//
//    @Autowired
//    public DataSourceChangedEventProducer(@Qualifier("dataSourceChangedChannel") MessageChannel startupEventChannel) {
//        this.startupEventChannel = startupEventChannel;
//    }
//
//    @PostConstruct
//    public void publishStartupEvent() {
//        log.info("Application startup complete. Publishing startup event...");
//
//        StartupMessage startupMessage = createStartupMessage();
//
//        boolean sent = startupEventChannel.send(
//                MessageBuilder.withPayload(startupMessage).setHeader("eventType", "APPLICATION_STARTUP").build(),
//                30000); // 30 second timeout
//
//        if (sent) {
//            log.info("Startup event published successfully");
//        } else {
//            log.error("Failed to publish startup event within timeout period");
//        }
//    }
//
//    /**
//     * Creates a startup message with relevant system information
//     */
//    private StartupMessage createStartupMessage() {
//        String hostName;
//        String ipAddress;
//
//        try {
//            InetAddress localHost = InetAddress.getLocalHost();
//            hostName = localHost.getHostName();
//            ipAddress = localHost.getHostAddress();
//        } catch (UnknownHostException e) {
//            log.warn("Unable to determine hostname or IP address", e);
//            hostName = "unknown-host";
//            ipAddress = "0.0.0.0";
//        }
//
//        // Collect some system properties
//        Properties sysProps = System.getProperties();
//        Map<String, String> systemProperties = new HashMap<>();
//        systemProperties.put("java.version", sysProps.getProperty("java.version"));
//        systemProperties.put("java.vendor", sysProps.getProperty("java.vendor"));
//        systemProperties.put("os.name", sysProps.getProperty("os.name"));
//        systemProperties.put("os.version", sysProps.getProperty("os.version"));
//        systemProperties.put("user.timezone", sysProps.getProperty("user.timezone"));
//
//        // Add application metadata
//        Map<String, Object> metadata = new HashMap<>();
//        metadata.put("startedAt", LocalDateTime.now());
//
//        return StartupMessage.builder()
//                .applicationName(applicationName)
//                .instanceId(instanceId)
//                .hostName(hostName)
//                .ipAddress(ipAddress)
//                .startupTime(LocalDateTime.now())
//                .systemProperties(systemProperties)
//                .applicationMetadata(metadata)
//                .build();
//    }
//}