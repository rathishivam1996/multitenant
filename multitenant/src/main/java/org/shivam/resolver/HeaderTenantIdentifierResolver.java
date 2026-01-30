package org.shivam.resolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class HeaderTenantIdentifierResolver implements TenantIdentifierResolver {

    private static final String TENANT_HEADER = "X-Tenant-ID";

    @Override
    public String resolveTenantIdentifier(HttpServletRequest request) {
        return request.getHeader(TENANT_HEADER);
    }
}