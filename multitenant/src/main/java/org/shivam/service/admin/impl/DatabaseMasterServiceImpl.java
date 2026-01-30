package org.shivam.service.admin.impl;

import org.shivam.model.admin.DatabaseMaster;
import org.shivam.repository.admin.DatabaseMasterRepository;
import org.shivam.service.admin.DatabaseMasterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class DatabaseMasterServiceImpl implements DatabaseMasterService {

    private final DatabaseMasterRepository databaseMasterRepository;

    @Autowired
    public DatabaseMasterServiceImpl(DatabaseMasterRepository databaseMasterRepository) {
        this.databaseMasterRepository = databaseMasterRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatabaseMaster> findAllActiveTenants() {
        return this.databaseMasterRepository.findAllActiveTenants();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DatabaseMaster> findTenantIdAndStatus(@NonNull String tenantId, @Nullable Boolean status) {
        if (!StringUtils.hasText(tenantId)) throw new IllegalArgumentException("Tenant ID cannot be null or empty");
        return this.databaseMasterRepository.findTenantIdAndStatus(tenantId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DatabaseMaster> findActiveByTenantId(@NonNull String tenantId) {
        if (!StringUtils.hasText(tenantId)) throw new IllegalArgumentException("Tenant ID cannot be null or empty");
        return this.databaseMasterRepository.findActiveByTenantId(tenantId);
    }
}
