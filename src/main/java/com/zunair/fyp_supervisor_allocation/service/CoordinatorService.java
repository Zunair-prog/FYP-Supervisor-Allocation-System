package com.zunair.fyp_supervisor_allocation.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zunair.fyp_supervisor_allocation.entity.User;
import com.zunair.fyp_supervisor_allocation.entity.Supervisor;
import com.zunair.fyp_supervisor_allocation.entity.FypGroup;
import com.zunair.fyp_supervisor_allocation.repository.UserRepository;
import com.zunair.fyp_supervisor_allocation.repository.SupervisorRepository;
import com.zunair.fyp_supervisor_allocation.repository.FypGroupRepository;

@Service
public class CoordinatorService {

    private final UserRepository userRepository;
    private final SupervisorRepository supervisorRepository;
    private final FypGroupRepository groupRepository;
    private final PasswordEncoder passwordEncoder;

    public CoordinatorService(
            UserRepository userRepository,
            SupervisorRepository supervisorRepository,
            FypGroupRepository groupRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.supervisorRepository = supervisorRepository;
        this.groupRepository = groupRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Supervisor createSupervisor(
            String fullName,
            String email,
            String password,
            String department,
            String specialization,
            Integer maxGroups) {

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Enter valid details. Password must contain at least 8 characters.");
        }

        if (maxGroups == null || maxGroups < 1) {
            throw new IllegalArgumentException(
                    "Maximum groups must be at least 1.");
        }

        String cleanEmail = email.trim().toLowerCase();

        if (userRepository.findByEmail(cleanEmail).isPresent()) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(cleanEmail);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole("SUPERVISOR");
        user.setIsActive(true);

        User savedUser = userRepository.save(user);

        Supervisor supervisor = new Supervisor();
        supervisor.setUser(savedUser);
        supervisor.setDepartment(department);
        supervisor.setSpecialization(specialization);
        supervisor.setMaxGroups(maxGroups);

        return supervisorRepository.save(supervisor);
    }

    // Manually allocate an unallocated group
    @Transactional
    public String manuallyAllocateGroup(
            Integer groupId,
            Integer supervisorId) {

        FypGroup group = groupRepository.findById(groupId)
                .orElseThrow(() ->
                        new IllegalArgumentException("FYP group not found."));

        Supervisor supervisor = supervisorRepository.findById(supervisorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Supervisor not found."));

        if (!"UNALLOCATED".equals(group.getStatus())) {
            throw new IllegalArgumentException(
                    "Only unallocated groups can be manually assigned.");
        }

        int assignedGroups = groupRepository
                .findByAssignedSupervisorSupervisorId(supervisorId)
                .size();

        if (assignedGroups >= supervisor.getMaxGroups()) {
            throw new IllegalArgumentException(
                    "This supervisor has reached maximum group capacity.");
        }

        group.setAssignedSupervisor(supervisor);
        group.setStatus("ALLOCATED");

        groupRepository.save(group);

        return "Group manually allocated successfully.";
    }
}