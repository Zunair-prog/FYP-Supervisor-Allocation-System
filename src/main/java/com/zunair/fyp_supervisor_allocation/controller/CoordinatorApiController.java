package com.zunair.fyp_supervisor_allocation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zunair.fyp_supervisor_allocation.entity.Supervisor;
import com.zunair.fyp_supervisor_allocation.service.CoordinatorService;

@RestController
@RequestMapping("/api/coordinator")
public class CoordinatorApiController {

    private final CoordinatorService coordinatorService;

    public CoordinatorApiController(CoordinatorService coordinatorService) {
        this.coordinatorService = coordinatorService;
    }

    public record SupervisorRequest(
            String fullName,
            String email,
            String password,
            String department,
            String specialization,
            Integer maxGroups
    ) {}

    @PostMapping("/supervisors")
    public ResponseEntity<?> createSupervisor(
            @RequestBody SupervisorRequest request) {

        try {
            Supervisor supervisor = coordinatorService.createSupervisor(
                    request.fullName(),
                    request.email(),
                    request.password(),
                    request.department(),
                    request.specialization(),
                    request.maxGroups()
            );

            return ResponseEntity.ok(
                    "Supervisor account created successfully. Supervisor ID: "
                            + supervisor.getSupervisorId()
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}