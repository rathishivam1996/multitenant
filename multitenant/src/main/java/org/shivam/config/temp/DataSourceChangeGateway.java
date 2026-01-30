package org.shivam.config.temp;

/// **
// * Spring Integration messaging gateway for datasource change events
// */
//@MessagingGateway
//public interface DataSourceChangeGateway {
//
//    /**
//     * Sends an update notification to all registered listeners
//     *
//     * @param updatedDataSources Map of tenant IDs to their updated DataSource instances
//     * @return true if the message was sent successfully, false otherwise
//     */
//    @Gateway(requestChannel = "dataSourceChangedChannel")
//    boolean notifyDataSourceChanged(Map<String, DataSource> updatedDataSources);
//}