package com.zunair.fyp_supervisor_allocation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zunair.fyp_supervisor_allocation.entity.Supervisor;

@Repository
public interface SupervisorRepository
        extends JpaRepository<Supervisor, Integer> {

    List<Supervisor> findAllByOrderBySupervisorIdAsc();

    // Find supervisor using login email
    Optional<Supervisor> findByUserEmail(String email);
}