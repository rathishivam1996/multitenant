package org.shivam.controller;

import org.shivam.model.tenant.GroupMaster;
import org.shivam.service.tenant.GroupMasterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/group-master")
public class GroupMasterController {

    private final GroupMasterService groupMasterService;

    public GroupMasterController(GroupMasterService groupMasterService) {
        this.groupMasterService = groupMasterService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupMaster> getGroupMasterById(@PathVariable("id") int id) {
        Optional<GroupMaster> groupMaster = groupMasterService.getGroupMasterById(id);
        return groupMaster.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<GroupMaster>> getAllGroupMasters() {
        List<GroupMaster> groupMasters = groupMasterService.getAllGroupMasters();
        return ResponseEntity.ok(groupMasters);
    }

    @PostMapping
    public ResponseEntity<GroupMaster> createGroupMaster(@RequestBody GroupMaster groupMaster) {
        GroupMaster createdGroupMaster = groupMasterService.createGroupMaster(groupMaster);
        return new ResponseEntity<>(createdGroupMaster, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GroupMaster> updateGroupMaster(@PathVariable int id,
                                                         @RequestBody GroupMaster groupMasterDetails) {
        try {
            GroupMaster updatedGroupMaster = groupMasterService.updateGroupMaster(id, groupMasterDetails);
            return ResponseEntity.ok(updatedGroupMaster);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroupMaster(@PathVariable int id) {
        groupMasterService.deleteGroupMaster(id);
        return ResponseEntity.noContent().build();
    }

}
