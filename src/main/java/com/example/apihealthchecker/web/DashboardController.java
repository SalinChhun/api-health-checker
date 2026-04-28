package com.example.apihealthchecker.web;

import com.example.apihealthchecker.health.DashboardSnapshot;
import com.example.apihealthchecker.health.HealthCheckService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DashboardController {

    private final HealthCheckService healthCheckService;

    public DashboardController(HealthCheckService healthCheckService) {
        this.healthCheckService = healthCheckService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("snapshot", healthCheckService.getDashboardSnapshot());
        return "dashboard";
    }

    @GetMapping("/api/health")
    @ResponseBody
    public DashboardSnapshot dashboardData() {
        return healthCheckService.getDashboardSnapshot();
    }
}
