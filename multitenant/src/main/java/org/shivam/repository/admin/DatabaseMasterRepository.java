package org.shivam.repository.admin;

import org.shivam.model.admin.DatabaseMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DatabaseMasterRepository extends JpaRepository<DatabaseMaster, String> {

    @Query(value = """
                   SELECT dbm
                   FROM DatabaseMaster dbm
                   WHERE dbm.isActive = true
                   """
    )
    List<DatabaseMaster> findAllActiveTenants();

    @Query(value = """
                   SELECT dbm
                   FROM DatabaseMaster dbm
                   WHERE dbm.tenantId = :tenantId
                   AND (:status IS NULL OR dbm.isActive = :status)
                   """
    )
    Optional<DatabaseMaster> findTenantIdAndStatus(@NonNull @Param("tenantId") String tenantId,
                                                   @Nullable @Param("status") Boolean status);

    @Query(value = """
                   SELECT dbm
                   FROM DatabaseMaster dbm
                   WHERE dbm.tenantId = :tenantId
                   AND dbm.isActive = true
                   """
    )
    Optional<DatabaseMaster> findActiveByTenantId(@NonNull @Param("tenantId") String tenantId);

}
