package org.shivam.resolver;

import jakarta.servlet.http.HttpServletRequest;

public interface TenantIdentifierResolver {
    /**
     * Extract the tenant identifier from the HTTP request.
     *
     * @param request the incoming HTTP request
     * @return the tenant identifier, or null if not found
     */
    String resolveTenantIdentifier(HttpServletRequest request);
}