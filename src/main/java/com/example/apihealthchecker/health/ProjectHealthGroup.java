package com.example.apihealthchecker.health;

import java.util.List;

public record ProjectHealthGroup(
        Long projectId,
        String projectName,
        List<ServiceHealthStatus> services) {
}
