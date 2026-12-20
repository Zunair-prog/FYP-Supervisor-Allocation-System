package com.zunair.fyp_supervisor_allocation.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zunair.fyp_supervisor_allocation.entity.FypGroup;
import com.zunair.fyp_supervisor_allocation.entity.Supervisor;
import com.zunair.fyp_supervisor_allocation.entity.SupervisorPreference;
import com.zunair.fyp_supervisor_allocation.repository.FypGroupRepository;
import com.zunair.fyp_supervisor_allocation.repository.SupervisorPreferenceRepository;
import com.zunair.fyp_supervisor_allocation.repository.SupervisorRepository;

@Service
public class SupervisorDecisionService {

    private final FypGroupRepository groupRepository;
    private final SupervisorRepository supervisorRepository;
    private final SupervisorPreferenceRepository preferenceRepository;

    public SupervisorDecisionService(
            FypGroupRepository groupRepository,
            SupervisorRepository supervisorRepository,
            SupervisorPreferenceRepository preferenceRepository) {

        this.groupRepository = groupRepository;
        this.supervisorRepository = supervisorRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional
    public String makeDecision(Integer groupId, String supervisorEmail,
            String decision) {

        FypGroup group = groupRepository.findById(groupId)
                .orElseThrow(() ->
                        new IllegalArgumentException("FYP group not found."));

        Supervisor supervisor = supervisorRepository
                .findByUserEmail(supervisorEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Supervisor not found."));

        if (!"PENDING".equals(group.getStatus())) {
            throw new IllegalArgumentException(
                    "This group is no longer pending.");
        }

        Integer rank = group.getCurrentPreferenceRank();

if (rank == null) {
    rank = 1;
    group.setCurrentPreferenceRank(1);
    groupRepository.save(group);
}

        List<SupervisorPreference> preferences =
                preferenceRepository
                .findByFypGroupGroupIdAndPreferenceRank(groupId, rank);

        SupervisorPreference currentPreference = preferences.stream()
                .filter(p -> p.getSupervisor().getSupervisorId()
                        .equals(supervisor.getSupervisorId()))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "This group is not currently assigned to you."));

        if ("ACCEPT".equalsIgnoreCase(decision)) {

            int acceptedGroups = groupRepository
                    .findByAssignedSupervisorSupervisorId(
                            supervisor.getSupervisorId()).size();

            if (acceptedGroups >= supervisor.getMaxGroups()) {
                throw new IllegalArgumentException(
                        "Your maximum group capacity has been reached.");
            }

            group.setAssignedSupervisor(supervisor);
            group.setStatus("ALLOCATED");

            groupRepository.save(group);

            return "FYP group accepted successfully.";

        } else if ("REJECT".equalsIgnoreCase(decision)) {

            int nextRank = rank + 1;

            List<SupervisorPreference> nextPreferences =
                    preferenceRepository
                    .findByFypGroupGroupIdAndPreferenceRank(
                            groupId, nextRank);

            group.setAssignedSupervisor(null);

            if (nextPreferences.isEmpty()) {
                group.setStatus("UNALLOCATED");
                groupRepository.save(group);

                return "Request rejected. No more preferences available. Group is UNALLOCATED.";
            }

            group.setCurrentPreferenceRank(nextRank);
            group.setStatus("PENDING");

            groupRepository.save(group);

            return "Request rejected. Forwarded to the next preferred supervisor.";

        } else {
            throw new IllegalArgumentException(
                    "Invalid decision. Use ACCEPT or REJECT.");
        }
    }
}