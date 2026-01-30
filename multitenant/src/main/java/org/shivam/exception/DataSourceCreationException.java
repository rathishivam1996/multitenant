package org.shivam.exception;

import org.springframework.lang.NonNull;

public class DataSourceCreationException extends RuntimeException {
    public DataSourceCreationException(@NonNull String message) {
        super(message);
    }

    public DataSourceCreationException(@NonNull String tenantId, @NonNull Exception e) {
        super("Could not create DataSource for tenant: " + tenantId, e);
    }
}
