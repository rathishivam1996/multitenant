package org.shivam.config.tenant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;

@Slf4j
@Component
public class DataSourceChangedEventConsumer {

    @ServiceActivator(inputChannel = "dataSourceChangedChannel")
    public void processStartupEvent(Message<Map<String, DataSource>> message) {
        log.info("DataSourceChangedEvent received: {} data sources", message.getPayload().size());

        // Additional debugging
        log.debug("Message headers: {}", message.getHeaders());

        // Process the message payload
        Map<String, DataSource> dataSources = message.getPayload();
        dataSources.forEach((tenantId, dataSource) ->
                log.debug("DataSource for tenant: {}", tenantId));
    }
}