package com.zunair.fyp_supervisor_allocation.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zunair.fyp_supervisor_allocation.entity.FypGroupMember;
import com.zunair.fyp_supervisor_allocation.entity.Supervisor;
import com.zunair.fyp_supervisor_allocation.entity.SupervisorPreference;
import com.zunair.fyp_supervisor_allocation.repository.FypGroupMemberRepository;
import com.zunair.fyp_supervisor_allocation.repository.SupervisorPreferenceRepository;
import com.zunair.fyp_supervisor_allocation.repository.SupervisorRepository;

@Service
public class SupervisorPreferenceService {

    private final FypGroupMemberRepository memberRepository;
    private final SupervisorRepository supervisorRepository;
    private final SupervisorPreferenceRepository preferenceRepository;

    public SupervisorPreferenceService(
            FypGroupMemberRepository memberRepository,
            SupervisorRepository supervisorRepository,
            SupervisorPreferenceRepository preferenceRepository) {

        this.memberRepository = memberRepository;
        this.supervisorRepository = supervisorRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional
    public void savePreferences(
            String studentEmail,
            List<Integer> supervisorIds) {

        if (supervisorIds == null || supervisorIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select at least one supervisor.");
        }

        List<FypGroupMember> memberships =
                memberRepository.findByStudentEmail(studentEmail);

        FypGroupMember leaderMembership = memberships.stream()
                .filter(member -> Boolean.TRUE.equals(member.getIsLeader()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Only the group leader can submit preferences."));

        var group = leaderMembership.getFypGroup();

        Set<Integer> uniqueIds = new HashSet<>(supervisorIds);

        if (uniqueIds.size() != supervisorIds.size()) {
            throw new IllegalArgumentException(
                    "You cannot select the same supervisor twice.");
        }

        List<SupervisorPreference> preferences = new ArrayList<>();

        for (int i = 0; i < supervisorIds.size(); i++) {

            Supervisor supervisor = supervisorRepository
                    .findById(supervisorIds.get(i))
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Selected supervisor was not found."));

            SupervisorPreference preference = new SupervisorPreference();
            preference.setFypGroup(group);
            preference.setSupervisor(supervisor);
            preference.setPreferenceRank(i + 1);

            preferences.add(preference);
        }

        preferenceRepository.deleteAll(
                preferenceRepository
                        .findByFypGroupGroupIdOrderByPreferenceRankAsc(
                                group.getGroupId()));

        preferenceRepository.saveAll(preferences);
    }

    public List<SupervisorPreference> getPreferences(String studentEmail) {

        List<FypGroupMember> memberships =
                memberRepository.findByStudentEmail(studentEmail);

        FypGroupMember membership = memberships.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "You are not registered in an FYP group."));

        return preferenceRepository
                .findByFypGroupGroupIdOrderByPreferenceRankAsc(
                        membership.getFypGroup().getGroupId());
    }
}