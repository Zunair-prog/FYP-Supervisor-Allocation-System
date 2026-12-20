package com.zunair.fyp_supervisor_allocation.controller;

import java.security.Principal;
import java.util.regex.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zunair.fyp_supervisor_allocation.entity.StudentProfile;
import com.zunair.fyp_supervisor_allocation.service.StudentProfileService;

@RestController
@RequestMapping("/api/student/profile")
public class StudentProfileController {

    private final StudentProfileService profileService;

    public StudentProfileController(StudentProfileService profileService) {
        this.profileService = profileService;
    }

    public record ProfileRequest(
            String rollNumber,
            String department,
            Integer semester,
            String phoneNumber
    ) {}

    public record ProfileResponse(
            Integer profileId,
            String fullName,
            String email,
            String rollNumber,
            String department,
            Integer semester,
            String phoneNumber
    ) {}

    private static final Pattern ROLL_PATTERN =
            Pattern.compile("^[0-9]{8}-[0-9]{3}$");

    private static final Pattern DEPARTMENT_PATTERN =
            Pattern.compile("^[A-Za-z ]+$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{11}$");

    private ProfileResponse convertToResponse(StudentProfile profile) {
        return new ProfileResponse(
                profile.getProfileId(),
                profile.getUser().getFullName(),
                profile.getUser().getEmail(),
                profile.getRollNumber(),
                profile.getDepartment(),
                profile.getSemester(),
                profile.getPhoneNumber()
        );
    }

    @GetMapping
    public ResponseEntity<?> getProfile(Principal principal) {

        return profileService.getProfile(principal.getName())
                .<ResponseEntity<?>>map(profile ->
                        ResponseEntity.ok(convertToResponse(profile)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping
    public ResponseEntity<?> saveProfile(
            @RequestBody ProfileRequest request,
            Principal principal) {

        if (request == null) {
            return ResponseEntity.badRequest()
                    .body("Profile information is required.");
        }

        String rollNumber = request.rollNumber() == null
                ? "" : request.rollNumber().trim();

        String department = request.department() == null
                ? "" : request.department().trim();

        String phoneNumber = request.phoneNumber() == null
                ? "" : request.phoneNumber().trim();

        Integer semester = request.semester();

        // Roll Number validation
        if (!ROLL_PATTERN.matcher(rollNumber).matches()) {
            return ResponseEntity.badRequest()
                    .body("Roll Number must follow 12345678-123 format.");
        }

        // Department validation
        if (!DEPARTMENT_PATTERN.matcher(department).matches()) {
            return ResponseEntity.badRequest()
                    .body("Department must contain English letters only.");
        }

        // Semester validation
        if (semester == null ||
                (semester != 6 && semester != 7 && semester != 8)) {
            return ResponseEntity.badRequest()
                    .body("Semester must be 6, 7 or 8.");
        }

        // Phone Number validation
        if (!PHONE_PATTERN.matcher(phoneNumber).matches()) {
            return ResponseEntity.badRequest()
                    .body("Phone Number must contain exactly 11 digits.");
        }

        try {
            StudentProfile profile = profileService.saveProfile(
                    principal.getName(),
                    rollNumber,
                    department,
                    semester,
                    phoneNumber
            );

            return ResponseEntity.ok(convertToResponse(profile));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}