package com.zunair.fyp_supervisor_allocation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CoordinatorController {

    @GetMapping("/coordinator/dashboard")
    public String coordinatorDashboard() {
        return "forward:/coordinator/dashboard.html";
    }
}