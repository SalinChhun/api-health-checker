package com.example.apihealthchecker.health;

import java.time.Instant;

public record ServiceHealthStatus(
        Long projectId,
        String projectName,
        String name,
        String url,
        String status,
        int httpStatus,
        long responseTimeMs,
        String details,
        Instant checkedAt) {

    public boolean isUp() {
        return "UP".equalsIgnoreCase(status);
    }
}
