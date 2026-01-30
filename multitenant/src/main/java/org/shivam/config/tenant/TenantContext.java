package org.shivam.config.tenant;

public class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
        // private constructor
    }

    public static String getCurrentTenantId() {
        return CURRENT_TENANT.get() != null ? CURRENT_TENANT.get() : "tenant1";
    }

    public static void setCurrentTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}