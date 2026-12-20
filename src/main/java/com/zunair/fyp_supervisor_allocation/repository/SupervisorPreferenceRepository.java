package com.zunair.fyp_supervisor_allocation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zunair.fyp_supervisor_allocation.entity.SupervisorPreference;

@Repository
public interface SupervisorPreferenceRepository
        extends JpaRepository<SupervisorPreference, Integer> {

    List<SupervisorPreference> findByFypGroupGroupIdOrderByPreferenceRankAsc(
            Integer groupId);

    boolean existsByFypGroupGroupId(Integer groupId);

    List<SupervisorPreference>
        findBySupervisorUserEmailOrderByFypGroupGroupIdAscPreferenceRankAsc(
            String email);

    // Find a supervisor preference by group and preference rank
    List<SupervisorPreference> findByFypGroupGroupIdAndPreferenceRank(
            Integer groupId, Integer preferenceRank);
}