package com.zunair.fyp_supervisor_allocation.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zunair.fyp_supervisor_allocation.entity.SupervisorPreference;
import com.zunair.fyp_supervisor_allocation.repository.SupervisorPreferenceRepository;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorRequestController {

    private final SupervisorPreferenceRepository preferenceRepository;

    public SupervisorRequestController(
            SupervisorPreferenceRepository preferenceRepository) {
        this.preferenceRepository = preferenceRepository;
    }

    public record RequestResponse(
            Integer groupId,
            String groupName,
            String projectTitle,
            String studentName,
            String status,
            Integer preferenceRank) {
    }

    @GetMapping("/requests")
    public List<RequestResponse> getRequests(Principal principal) {

        List<SupervisorPreference> preferences =
                preferenceRepository
                .findBySupervisorUserEmailOrderByFypGroupGroupIdAscPreferenceRankAsc(
                        principal.getName());

        return preferences.stream()
                .map(p -> new RequestResponse(
                        p.getFypGroup().getGroupId(),
                        p.getFypGroup().getGroupName(),
                        p.getFypGroup().getProjectTitle(),
                        p.getFypGroup().getLeader().getFullName(),
                        p.getFypGroup().getStatus(),
                        p.getPreferenceRank()))
                .toList();
    }
}