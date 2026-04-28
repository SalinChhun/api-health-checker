package com.example.apihealthchecker.health;

import java.time.Instant;
import java.util.List;

public record DashboardSnapshot(
        Instant generatedAt,
        long refreshIntervalMs,
        int totalServices,
        int upServices,
        int downServices,
        List<ServiceHealthStatus> services,
        List<ProjectHealthGroup> projects) {
}
