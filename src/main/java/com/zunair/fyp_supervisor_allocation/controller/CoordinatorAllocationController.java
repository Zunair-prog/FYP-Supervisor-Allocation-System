package com.zunair.fyp_supervisor_allocation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zunair.fyp_supervisor_allocation.service.CoordinatorService;

@RestController
@RequestMapping("/api/coordinator")
public class CoordinatorAllocationController {

    private final CoordinatorService coordinatorService;

    public CoordinatorAllocationController(CoordinatorService coordinatorService) {
        this.coordinatorService = coordinatorService;
    }

    public record AllocationRequest(
            Integer groupId,
            Integer supervisorId) {
    }

    @PostMapping("/allocate")
    public ResponseEntity<?> allocateGroup(
            @RequestBody AllocationRequest request) {

        try {
            String message = coordinatorService.manuallyAllocateGroup(
                    request.groupId(),
                    request.supervisorId());

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
