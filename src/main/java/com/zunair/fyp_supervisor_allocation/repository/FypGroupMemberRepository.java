package com.zunair.fyp_supervisor_allocation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zunair.fyp_supervisor_allocation.entity.FypGroupMember;

@Repository
public interface FypGroupMemberRepository
        extends JpaRepository<FypGroupMember, Integer> {

    List<FypGroupMember> findByStudentEmail(String email);

    boolean existsByStudentEmail(String email);

    Optional<FypGroupMember> findByStudentEmailAndIsLeaderTrue(String email);

    // Find all members of a particular FYP group
    List<FypGroupMember> findByFypGroupGroupId(Integer groupId);
}