package org.shivam.service.admin;

import org.shivam.model.admin.DatabaseMaster;

import java.util.List;
import java.util.Optional;

public interface DatabaseMasterService {

    List<DatabaseMaster> findAllActiveTenants();

    Optional<DatabaseMaster> findTenantIdAndStatus(String tenantId, Boolean status);

    Optional<DatabaseMaster> findActiveByTenantId(String tenantId);
}
