package org.shivam.config.tenant;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import org.springframework.integration.channel.PublishSubscribeChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.messaging.MessageChannel;

import java.util.concurrent.Executor;

@Configuration
@EnableIntegration
public class DataSourceChangedChannelConfig {

    @Bean(name = "dataSourceChangedChannel")
    @Description("Channel for publishing datasource change events")
    public MessageChannel dataSourceChangedChannel(@Qualifier("cpuBoundExecutor") Executor executor) {
        return new PublishSubscribeChannel(executor);
    }
}
