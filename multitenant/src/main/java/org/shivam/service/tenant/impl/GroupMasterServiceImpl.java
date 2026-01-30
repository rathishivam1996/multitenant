package org.shivam.service.tenant.impl;

import lombok.extern.slf4j.Slf4j;
import org.shivam.model.tenant.GroupMaster;
import org.shivam.repository.tenant.GroupMasterRepository;
import org.shivam.service.tenant.GroupMasterService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class GroupMasterServiceImpl implements GroupMasterService {


    private final GroupMasterRepository groupMasterRepository;

    public GroupMasterServiceImpl(GroupMasterRepository groupMasterRepository) {
        this.groupMasterRepository = groupMasterRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GroupMaster> getGroupMasterById(int id) {
        return groupMasterRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupMaster> getAllGroupMasters() {
        return groupMasterRepository.findAll();
    }

    @Override
    @Transactional
    public GroupMaster createGroupMaster(GroupMaster groupMaster) {
        return groupMasterRepository.save(groupMaster);
    }

    @Override
    @Transactional
    public GroupMaster updateGroupMaster(int id, GroupMaster groupMaster) {
        return groupMasterRepository.findById(id).map(group -> {
            group.setDesc(groupMaster.getDesc());
            group.setCode(groupMaster.getCode());
            group.setRemarks(groupMaster.getRemarks());
            group.setActive(groupMaster.isActive());
            return groupMasterRepository.save(group);
        }).orElseThrow(() -> new RuntimeException("Group Master not found with id: " + id));
    }

    @Override
    @Transactional
    public void deleteGroupMaster(int id) {
        groupMasterRepository.deleteById(id);
    }

}
