package com.zunair.fyp_supervisor_allocation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zunair.fyp_supervisor_allocation.entity.FypGroup;

@Repository
public interface FypGroupRepository
        extends JpaRepository<FypGroup, Integer> {

    List<FypGroup> findByAssignedSupervisorSupervisorId(
            Integer supervisorId);
}