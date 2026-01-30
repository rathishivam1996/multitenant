package org.shivam.model.tenant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Message payload that will be sent when the application starts up.
 * Contains basic information about the application instance.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartupMessage implements Serializable {

    private String applicationName;
    private String instanceId;
    private String hostName;
    private String ipAddress;
    private LocalDateTime startupTime;
    private Map<String, Object> applicationMetadata;
    private Map<String, String> systemProperties;

    // Add any additional fields you want to include in your startup event
}