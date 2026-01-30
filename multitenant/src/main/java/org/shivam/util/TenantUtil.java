package org.shivam.util;


import org.shivam.config.tenant.TenantContext;

public class TenantUtil {

    private TenantUtil() {
        // only static util methods
    }

    public static String getTenantPrimaryHashKey(String primaryHashKey) {
        String tenantId = TenantContext.getCurrentTenantId();
        if (tenantId == null) {
            tenantId = "default";
        }
        return tenantId + ":" + primaryHashKey;
    }

    public static String getTenantAlternateHashKey(String alternateHashKey) {
        String tenantId = TenantContext.getCurrentTenantId();
        if (tenantId == null) {
            tenantId = "default";
        }
        return tenantId + ":" + alternateHashKey;
    }

}
