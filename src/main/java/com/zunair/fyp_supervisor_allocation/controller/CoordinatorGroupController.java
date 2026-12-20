
package com.zunair.fyp_supervisor_allocation.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zunair.fyp_supervisor_allocation.repository.FypGroupRepository;
import com.zunair.fyp_supervisor_allocation.repository.SupervisorRepository;

@RestController
@RequestMapping("/api/coordinator")
public class CoordinatorGroupController {

    private final FypGroupRepository groupRepository;
    private final SupervisorRepository supervisorRepository;

    public CoordinatorGroupController(
            FypGroupRepository groupRepository,
            SupervisorRepository supervisorRepository) {

        this.groupRepository = groupRepository;
        this.supervisorRepository = supervisorRepository;
    }

    public record GroupResponse(
            Integer groupId,
            String groupName,
            String projectTitle,
            String studentName,
            String status,
            String supervisorName) {
    }

    public record SupervisorResponse(
            Integer supervisorId,
            String fullName,
            Integer maxGroups) {
    }

    // Get all FYP groups
    @GetMapping("/groups")
    public List<GroupResponse> getAllGroups() {

        return groupRepository.findAll()
                .stream()
                .map(group -> new GroupResponse(
                        group.getGroupId(),
                        group.getGroupName(),
                        group.getProjectTitle(),
                        group.getLeader().getFullName(),
                        group.getStatus(),
                        group.getAssignedSupervisor() == null
                                ? "Not Assigned"
                                : group.getAssignedSupervisor()
                                        .getUser().getFullName()
                ))
                .toList();
    }

    // Get all supervisors
    @GetMapping("/supervisors")
    public List<SupervisorResponse> getAllSupervisors() {

        return supervisorRepository.findAll()
                .stream()
                .map(supervisor -> new SupervisorResponse(
                        supervisor.getSupervisorId(),
                        supervisor.getUser().getFullName(),
                        supervisor.getMaxGroups()
                ))
                .toList();
    }
}