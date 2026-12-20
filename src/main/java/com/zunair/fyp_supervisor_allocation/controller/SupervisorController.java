package com.zunair.fyp_supervisor_allocation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SupervisorController {

    @GetMapping("/supervisor/dashboard")
    public String supervisorDashboard() {
        return "forward:/supervisor/dashboard.html";
    }
}