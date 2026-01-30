package org.shivam.service.tenant.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.shivam.config.tenant.TenantContext;
import org.shivam.resolver.HeaderTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.HandlerInterceptor;

@Service
public class TenantContextInterceptor implements HandlerInterceptor {

    private final HeaderTenantIdentifierResolver tenantIdentifierResolver;

    @Autowired
    public TenantContextInterceptor(HeaderTenantIdentifierResolver tenantIdentifierResolver) {
        this.tenantIdentifierResolver = tenantIdentifierResolver;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws Exception {
        String tenantId = tenantIdentifierResolver.resolveTenantIdentifier(request);
        if (tenantId == null || tenantId.isEmpty()) {
            // Optionally, you can set a default tenant or throw an exception
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tenant ID is missing in the request header.");
            return false;
        }
        TenantContext.setCurrentTenantId(tenantId);
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                @NonNull Object handler, @Nullable Exception ex)
            throws Exception {
        TenantContext.clear();
    }

}
