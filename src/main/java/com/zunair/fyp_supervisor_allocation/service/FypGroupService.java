package com.zunair.fyp_supervisor_allocation.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zunair.fyp_supervisor_allocation.entity.FypGroup;
import com.zunair.fyp_supervisor_allocation.entity.FypGroupMember;
import com.zunair.fyp_supervisor_allocation.entity.User;
import com.zunair.fyp_supervisor_allocation.repository.FypGroupMemberRepository;
import com.zunair.fyp_supervisor_allocation.repository.FypGroupRepository;
import com.zunair.fyp_supervisor_allocation.repository.UserRepository;

@Service
public class FypGroupService {

    private final FypGroupRepository groupRepository;
    private final FypGroupMemberRepository memberRepository;
    private final UserRepository userRepository;

    public FypGroupService(
            FypGroupRepository groupRepository,
            FypGroupMemberRepository memberRepository,
            UserRepository userRepository) {

        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FypGroup createGroup(
            String leaderEmail,
            String groupName,
            String projectTitle,
            List<String> memberEmails) {

        if (groupName == null || groupName.isBlank()) {
            throw new IllegalArgumentException("Group name is required.");
        }

        User leader = userRepository.findByEmail(leaderEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Leader not found."));

        if (!"STUDENT".equalsIgnoreCase(leader.getRole())) {
            throw new IllegalArgumentException(
                    "Only students can create groups.");
        }

        if (memberRepository.existsByStudentEmail(leaderEmail)) {
            throw new IllegalArgumentException(
                    "You are already in a group.");
        }

        Set<String> emails = new HashSet<>();
        emails.add(leaderEmail.toLowerCase());

        if (memberEmails != null) {
            for (String email : memberEmails) {

                if (email == null || email.isBlank()) {
                    continue;
                }

                String cleanedEmail = email.trim().toLowerCase();

                if (!emails.add(cleanedEmail)) {
                    throw new IllegalArgumentException(
                            "Duplicate member email: " + cleanedEmail);
                }
            }
        }

        List<User> students = new ArrayList<>();

        for (String email : emails) {

            User student = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Student account not found: " + email));

            if (!"STUDENT".equalsIgnoreCase(student.getRole())) {
                throw new IllegalArgumentException(
                        "This account is not a student: " + email);
            }

            if (!email.equalsIgnoreCase(leaderEmail)
                    && memberRepository.existsByStudentEmail(email)) {

                throw new IllegalArgumentException(
                        "This student is already in another group: " + email);
            }

            students.add(student);
        }

        FypGroup group = new FypGroup();

        group.setGroupName(groupName.trim());
        group.setProjectTitle(projectTitle);
        group.setLeader(leader);

        FypGroup savedGroup = groupRepository.save(group);

        for (User student : students) {

            FypGroupMember member = new FypGroupMember();

            member.setFypGroup(savedGroup);
            member.setStudent(student);

            member.setIsLeader(
                    student.getEmail().equalsIgnoreCase(leaderEmail));

            memberRepository.save(member);
        }

        return savedGroup;
    }

    // Get groups belonging to the logged-in student
    public List<FypGroupMember> getMyGroups(String email) {
        return memberRepository.findByStudentEmail(email);
    }

    // Get ALL members belonging to a particular group
    public List<FypGroupMember> getGroupMembers(Integer groupId) {
        return memberRepository.findByFypGroupGroupId(groupId);
    }
}