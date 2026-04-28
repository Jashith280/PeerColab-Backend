package com.peerreview.controller;

import com.peerreview.entity.Group;
import com.peerreview.entity.GroupMember;
import com.peerreview.repository.GroupRepository;
import com.peerreview.repository.GroupMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<List<Group>> getGroupsBySubject(@PathVariable String subjectId) {
        return ResponseEntity.ok(groupRepository.findBySubjectId(subjectId));
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMember>> getGroupMembers(@PathVariable String groupId) {
        return ResponseEntity.ok(groupMemberRepository.findByGroupId(groupId));
    }

    @PostMapping("/{groupId}/join")
    public ResponseEntity<?> joinGroup(@PathVariable String groupId, @RequestParam String userId) {
        if (groupMemberRepository.findByGroupIdAndUserId(groupId, userId).isPresent()) {
            return ResponseEntity.badRequest().body("Already a member");
        }
        GroupMember member = new GroupMember();
        member.setGroupId(groupId);
        member.setUserId(userId);
        return ResponseEntity.ok(groupMemberRepository.save(member));
    }

    @DeleteMapping("/{groupId}/leave")
    public ResponseEntity<?> leaveGroup(@PathVariable String groupId, @RequestParam String userId) {
        groupMemberRepository.deleteByGroupIdAndUserId(groupId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping
    public ResponseEntity<Group> createGroup(@RequestBody Group group) {
        return ResponseEntity.ok(groupRepository.save(group));
    }
}
