package com.example.apihealthchecker.health;

import com.example.apihealthchecker.config.DashboardRefreshProperties;
import com.example.apihealthchecker.service.MonitoredService;
import com.example.apihealthchecker.service.MonitoredServiceRepository;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class HealthCheckService {

    private final DashboardRefreshProperties properties;
    private final MonitoredServiceRepository monitoredServiceRepository;
    private final WebClient webClient;

    public HealthCheckService(
            DashboardRefreshProperties properties,
            MonitoredServiceRepository monitoredServiceRepository,
            WebClient webClient) {
        this.properties = properties;
        this.monitoredServiceRepository = monitoredServiceRepository;
        this.webClient = webClient;
    }

    public DashboardSnapshot getDashboardSnapshot() {
        List<ServiceHealthStatus> statuses = monitoredServiceRepository.findByActiveTrueOrderByProjectNameAscNameAsc().stream()
                .filter(this::isVisibleInCurrentEnvironment)
                .map(this::checkService)
                .sorted(Comparator.comparing(ServiceHealthStatus::isUp)
                        .thenComparing(ServiceHealthStatus::projectName)
                        .thenComparing(ServiceHealthStatus::name))
                .toList();

        int upServices = (int) statuses.stream().filter(ServiceHealthStatus::isUp).count();
        List<ProjectHealthGroup> projects = statuses.stream()
                .collect(Collectors.groupingBy(
                        ServiceHealthStatus::projectName,
                        java.util.LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet()
                .stream()
                .map(entry -> new ProjectHealthGroup(
                        entry.getValue().get(0).projectId(),
                        entry.getKey(),
                        entry.getValue()))
                .toList();

        return new DashboardSnapshot(
                Instant.now(),
                properties.getRefreshInterval().toMillis(),
                statuses.size(),
                upServices,
                statuses.size() - upServices,
                statuses,
                projects);
    }

    private boolean isVisibleInCurrentEnvironment(MonitoredService service) {
        Set<String> visibleEnvironments = properties.getVisibleEnvironments().stream()
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.toSet());

        if (visibleEnvironments.isEmpty() || visibleEnvironments.contains("ALL")) {
            return true;
        }

        String projectEnvironment = service.getProject().getEnvironment();
        if (projectEnvironment == null || projectEnvironment.isBlank()) {
            return false;
        }

        return visibleEnvironments.contains(projectEnvironment.trim().toUpperCase());
    }

    private ServiceHealthStatus checkService(MonitoredService service) {
        Instant checkedAt = Instant.now();
        long start = System.nanoTime();

        try {
            var response = webClient.get()
                    .uri(service.getHealthUrl())
                    .retrieve()
                    .toEntity(Map.class)
                    .block(properties.getTimeout());

            long elapsedMs = elapsedMs(start);
            if (response == null) {
                return down(service, 0, elapsedMs, "No response received", checkedAt);
            }

            HttpStatusCode httpStatus = response.getStatusCode();
            Map<?, ?> body = response.getBody();
            String actuatorStatus = body != null && body.get("status") != null
                    ? String.valueOf(body.get("status"))
                    : "UNKNOWN";
            String status = httpStatus.is2xxSuccessful() ? actuatorStatus : "DOWN";
            String details = httpStatus.is2xxSuccessful()
                    ? "Actuator responded"
                    : "HTTP " + httpStatus.value();

            return new ServiceHealthStatus(
                    service.getProject().getId(),
                    service.getProject().getName(),
                    service.getName(),
                    service.getHealthUrl(),
                    status,
                    httpStatus.value(),
                    elapsedMs,
                    details,
                    checkedAt);
        } catch (Exception ex) {
            return down(service, 0, elapsedMs(start), rootMessage(ex), checkedAt);
        }
    }

    private ServiceHealthStatus down(
            MonitoredService service,
            int httpStatus,
            long responseTimeMs,
            String details,
            Instant checkedAt) {
        return new ServiceHealthStatus(
                service.getProject().getId(),
                service.getProject().getName(),
                service.getName(),
                service.getHealthUrl(),
                "DOWN",
                httpStatus,
                responseTimeMs,
                details,
                checkedAt);
    }

    private long elapsedMs(long start) {
        return Math.max(1, (System.nanoTime() - start) / 1_000_000);
    }

    private String rootMessage(Exception ex) {
        Throwable current = ex;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getMessage() != null ? current.getMessage() : current.getClass().getSimpleName();
    }
}
