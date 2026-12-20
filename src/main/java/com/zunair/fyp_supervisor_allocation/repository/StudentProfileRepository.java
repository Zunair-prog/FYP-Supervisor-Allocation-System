package com.zunair.fyp_supervisor_allocation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zunair.fyp_supervisor_allocation.entity.StudentProfile;

@Repository
public interface StudentProfileRepository
        extends JpaRepository<StudentProfile, Integer> {

    Optional<StudentProfile> findByUserEmail(String email);

    Optional<StudentProfile> findByRollNumber(String rollNumber);
}