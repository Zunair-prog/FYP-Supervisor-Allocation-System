package com.zunair.fyp_supervisor_allocation.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zunair.fyp_supervisor_allocation.service.SupervisorDecisionService;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorDecisionController {

    private final SupervisorDecisionService decisionService;

    public SupervisorDecisionController(
            SupervisorDecisionService decisionService) {
        this.decisionService = decisionService;
    }

    public record DecisionRequest(
            Integer groupId,
            String decision
    ) {}

    @PostMapping("/decision")
    public ResponseEntity<?> makeDecision(
            @RequestBody DecisionRequest request,
            Principal principal) {

        try {
            String message = decisionService.makeDecision(
                    request.groupId(),
                    principal.getName(),
                    request.decision()
            );

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}