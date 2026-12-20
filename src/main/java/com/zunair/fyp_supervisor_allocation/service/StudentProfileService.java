package com.zunair.fyp_supervisor_allocation.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.zunair.fyp_supervisor_allocation.entity.StudentProfile;
import com.zunair.fyp_supervisor_allocation.entity.User;
import com.zunair.fyp_supervisor_allocation.repository.StudentProfileRepository;
import com.zunair.fyp_supervisor_allocation.repository.UserRepository;

@Service
public class StudentProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;

    public StudentProfileService(
            StudentProfileRepository profileRepository,
            UserRepository userRepository) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public Optional<StudentProfile> getProfile(String email) {
        return profileRepository.findByUserEmail(email);
    }

    public StudentProfile saveProfile(
            String email,
            String rollNumber,
            String department,
            Integer semester,
            String phoneNumber) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("Student account not found"));

        Optional<StudentProfile> existingRoll =
                profileRepository.findByRollNumber(rollNumber);

        if (existingRoll.isPresent()
                && !existingRoll.get().getUser().getEmail().equals(email)) {
            throw new IllegalArgumentException(
                    "This roll number is already registered.");
        }

        StudentProfile profile = profileRepository.findByUserEmail(email)
                .orElseGet(StudentProfile::new);

        profile.setUser(user);
        profile.setRollNumber(rollNumber);
        profile.setDepartment(department);
        profile.setSemester(semester);
        profile.setPhoneNumber(phoneNumber);

        return profileRepository.save(profile);
    }
}