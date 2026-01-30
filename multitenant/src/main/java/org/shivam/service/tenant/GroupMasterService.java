package org.shivam.service.tenant;

import org.shivam.model.tenant.GroupMaster;

import java.util.List;
import java.util.Optional;

public interface GroupMasterService {
    Optional<GroupMaster> getGroupMasterById(int id);

    List<GroupMaster> getAllGroupMasters();

    GroupMaster createGroupMaster(GroupMaster product);

    GroupMaster updateGroupMaster(int id, GroupMaster productDetails);

    void deleteGroupMaster(int id);
}
