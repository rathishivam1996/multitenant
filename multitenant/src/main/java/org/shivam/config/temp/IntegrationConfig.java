//package org.shivam.config.tenant;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.integration.annotation.IntegrationComponentScan;
//import org.springframework.integration.channel.DirectChannel;
//import org.springframework.integration.config.EnableIntegration;
//import org.springframework.integration.dsl.IntegrationFlow;
//import org.springframework.messaging.MessageChannel;
//
//@Configuration
//@EnableIntegration
//@IntegrationComponentScan(basePackages = "org.shivam.config.tenant")
//public class IntegrationConfig {
//
//    @Bean(name = "dataSourceChangedChannel")
//    public MessageChannel multitenantDataSourceChangedChannel() {
//        return new DirectChannel();
//    }
//
//    @Bean
//    public IntegrationFlow loggingFlow() {
//        return IntegrationFlow.from("dataSourceChangedChannel")
//                .log()
//                .get();
//    }
//}