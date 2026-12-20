package com.zunair.fyp_supervisor_allocation.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zunair.fyp_supervisor_allocation.repository.SupervisorRepository;
import com.zunair.fyp_supervisor_allocation.service.SupervisorPreferenceService;

@RestController
@RequestMapping("/api/student")
public class SupervisorPreferenceController {

    private final SupervisorRepository supervisorRepository;
    private final SupervisorPreferenceService preferenceService;

    public SupervisorPreferenceController(
            SupervisorRepository supervisorRepository,
            SupervisorPreferenceService preferenceService) {

        this.supervisorRepository = supervisorRepository;
        this.preferenceService = preferenceService;
    }

    public record SupervisorResponse(
            Integer supervisorId,
            String fullName,
            String department,
            String specialization,
            Integer maxGroups
    ) {}

    public record PreferenceRequest(List<Integer> supervisorIds) {}

    public record PreferenceResponse(
            Integer supervisorId,
            String supervisorName,
            Integer preferenceRank
    ) {}

    @GetMapping("/supervisors")
    public ResponseEntity<List<SupervisorResponse>> getSupervisors() {

        List<SupervisorResponse> response =
                supervisorRepository.findAllByOrderBySupervisorIdAsc()
                .stream()
                .map(supervisor -> new SupervisorResponse(
                        supervisor.getSupervisorId(),
                        supervisor.getUser().getFullName(),
                        supervisor.getDepartment(),
                        supervisor.getSpecialization(),
                        supervisor.getMaxGroups()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/preferences")
    public ResponseEntity<?> savePreferences(
            @RequestBody PreferenceRequest request,
            Principal principal) {

        try {
            preferenceService.savePreferences(
                    principal.getName(),
                    request.supervisorIds()
            );

            return ResponseEntity.ok(
                    "Supervisor preferences saved successfully.");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/preferences")
    public ResponseEntity<?> getPreferences(Principal principal) {

        try {
            List<PreferenceResponse> response =
                    preferenceService.getPreferences(principal.getName())
                    .stream()
                    .map(preference -> new PreferenceResponse(
                            preference.getSupervisor().getSupervisorId(),
                            preference.getSupervisor().getUser().getFullName(),
                            preference.getPreferenceRank()
                    ))
                    .toList();

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
