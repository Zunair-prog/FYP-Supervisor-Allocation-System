package com.zunair.fyp_supervisor_allocation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zunair.fyp_supervisor_allocation.entity.FypProposal;

@Repository
public interface FypProposalRepository
        extends JpaRepository<FypProposal, Integer> {

    Optional<FypProposal> findByFypGroupGroupId(Integer groupId);
}