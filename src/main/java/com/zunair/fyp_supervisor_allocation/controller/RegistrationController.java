package com.zunair.fyp_supervisor_allocation.controller;

import java.util.regex.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zunair.fyp_supervisor_allocation.entity.User;
import com.zunair.fyp_supervisor_allocation.service.UserService;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    public record RegistrationRequest(
        String fullName,
        String email,
        String password
    ) {}

    private static final Pattern NAME_PATTERN =
        Pattern.compile("^[A-Za-z]+(?:[ '-][A-Za-z]+)*$");

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegistrationRequest request) {

        if (request.fullName() == null ||
            !NAME_PATTERN.matcher(request.fullName().trim()).matches()) {

            return ResponseEntity.badRequest()
                    .body("Invalid full name. Use letters only.");
        }

        if (request.email() == null ||
            !EMAIL_PATTERN.matcher(request.email().trim()).matches()) {

            return ResponseEntity.badRequest()
                    .body("Invalid email address. Example: ali@gmail.com");
        }

        if (request.password() == null ||
            request.password().length() < 8) {

            return ResponseEntity.badRequest()
                    .body("Password must contain at least 8 characters.");
        }

        User user = new User();

        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole("STUDENT");

        try {
            userService.registerUser(user, request.password());

            return ResponseEntity.ok(
                    "Student registered successfully!");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}