package org.shivam.repository.tenant;

import org.shivam.model.tenant.GroupMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupMasterRepository extends JpaRepository<GroupMaster, Integer> {

}
