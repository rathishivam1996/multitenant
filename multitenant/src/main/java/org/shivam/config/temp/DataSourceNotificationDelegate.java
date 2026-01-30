package org.shivam.config.temp;

/**
 * Notification delegate that uses Spring Integration Gateway to broadcast data source changes
 */
//@Slf4j
//@Component
//public class DataSourceNotificationDelegate {
//
//    private final DataSourceChangeGateway dataSourceChangeGateway;
//
//    @Autowired
//    public DataSourceNotificationDelegate(DataSourceChangeGateway dataSourceChangeGateway) {
//        this.dataSourceChangeGateway = dataSourceChangeGateway;
//    }
//
//    /**
//     * Publishes data source change events to all listeners via Spring Integration messaging
//     *
//     * @param updatedDataSources Map of tenant IDs to their updated DataSource instances
//     */
//    public void onDataSourceChanged(@NonNull final Map<String, DataSource> updatedDataSources) {
//        log.info("Publishing data source change event with {} sources", updatedDataSources.size());
//        boolean sent = dataSourceChangeGateway.notifyDataSourceChanged(updatedDataSources);
//
//        if (sent) {
//            log.debug("Successfully published data source change event");
//        } else {
//            log.warn("Failed to publish data source change event");
//        }
//    }
//}