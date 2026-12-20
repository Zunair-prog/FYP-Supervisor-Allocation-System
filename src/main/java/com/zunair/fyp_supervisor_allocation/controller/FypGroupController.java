package com.zunair.fyp_supervisor_allocation.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zunair.fyp_supervisor_allocation.entity.FypGroup;
import com.zunair.fyp_supervisor_allocation.entity.FypGroupMember;
import com.zunair.fyp_supervisor_allocation.entity.Supervisor;
import com.zunair.fyp_supervisor_allocation.service.FypGroupService;

@RestController
@RequestMapping("/api/student/groups")
public class FypGroupController {

    private final FypGroupService groupService;

    public FypGroupController(FypGroupService groupService) {
        this.groupService = groupService;
    }

    public record GroupRequest(
            String groupName,
            String projectTitle,
            List<String> memberEmails
    ) {}

    public record GroupResponse(
            Integer groupId,
            String groupName,
            String projectTitle,
            String status
    ) {}

    public record MemberResponse(
            String fullName,
            String email,
            boolean leader
    ) {}

    public record MyGroupResponse(
            Integer groupId,
            String groupName,
            String projectTitle,
            String status,
            String supervisorName,
            String supervisorDepartment,
            List<MemberResponse> members
    ) {}

    @PostMapping
    public ResponseEntity<?> createGroup(
            @RequestBody GroupRequest request,
            Principal principal) {

        try {

            FypGroup group = groupService.createGroup(
                    principal.getName(),
                    request.groupName(),
                    request.projectTitle(),
                    request.memberEmails()
            );

            return ResponseEntity.ok(new GroupResponse(
                    group.getGroupId(),
                    group.getGroupName(),
                    group.getProjectTitle(),
                    group.getStatus()
            ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }
    }

    @GetMapping
    public ResponseEntity<List<MyGroupResponse>> getMyGroups(
            Principal principal) {

        List<FypGroupMember> memberships =
                groupService.getMyGroups(principal.getName());

        List<MyGroupResponse> response = memberships.stream()

                .map(membership -> {

                    FypGroup group = membership.getFypGroup();

                    // Get ALL members of this group
                    List<MemberResponse> members =
                            groupService.getGroupMembers(group.getGroupId())
                                    .stream()
                                    .map(member -> new MemberResponse(
                                            member.getStudent().getFullName(),
                                            member.getStudent().getEmail(),
                                            Boolean.TRUE.equals(
                                                    member.getIsLeader())
                                    ))
                                    .toList();

                    Supervisor supervisor =
                            group.getAssignedSupervisor();

                    String supervisorName = supervisor == null
                            ? "Not Assigned"
                            : supervisor.getUser().getFullName();

                    String supervisorDepartment = supervisor == null
                            ? "Not Assigned"
                            : supervisor.getDepartment();

                    return new MyGroupResponse(
                            group.getGroupId(),
                            group.getGroupName(),
                            group.getProjectTitle(),
                            group.getStatus(),
                            supervisorName,
                            supervisorDepartment,
                            members
                    );

                })
                .toList();

        return ResponseEntity.ok(response);
    }
}