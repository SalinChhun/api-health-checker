package com.example.apihealthchecker.health;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.example.apihealthchecker.config.DashboardRefreshProperties;
import com.example.apihealthchecker.project.Project;
import com.example.apihealthchecker.service.MonitoredService;
import com.example.apihealthchecker.service.MonitoredServiceRepository;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class HealthCheckServiceTest {

    @Mock
    private MonitoredServiceRepository monitoredServiceRepository;

    @Test
    void returnsDashboardSnapshotWithUpAndDownServices() {
        DashboardRefreshProperties properties = new DashboardRefreshProperties();
        properties.setTimeout(Duration.ofSeconds(1));
        properties.setRefreshInterval(Duration.ofSeconds(15));

        Project project = new Project();
        project.setId(1L);
        project.setName("Checkout");

        MonitoredService up = new MonitoredService();
        up.setProject(project);
        up.setName("Accounts");
        up.setBaseUrl("http://accounts");
        up.setHealthPath("/actuator/health");

        MonitoredService down = new MonitoredService();
        down.setProject(project);
        down.setName("Payments");
        down.setBaseUrl("http://payments");
        down.setHealthPath("/actuator/health");

        when(monitoredServiceRepository.findByActiveTrueOrderByProjectNameAscNameAsc()).thenReturn(List.of(up, down));

        WebClient webClient = WebClient.builder()
                .exchangeFunction(request -> {
                    if (request.url().toString().contains("accounts")) {
                        return Mono.just(org.springframework.web.reactive.function.client.ClientResponse.create(
                                        org.springframework.http.HttpStatus.OK)
                                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                                .body("{\"status\":\"UP\"}")
                                .build());
                    }

                    return Mono.error(new IllegalStateException("Connection refused"));
                })
                .build();

        HealthCheckService service = new HealthCheckService(properties, monitoredServiceRepository, webClient);

        DashboardSnapshot snapshot = service.getDashboardSnapshot();

        assertThat(snapshot.totalServices()).isEqualTo(2);
        assertThat(snapshot.upServices()).isEqualTo(1);
        assertThat(snapshot.downServices()).isEqualTo(1);
        assertThat(snapshot.services()).extracting(ServiceHealthStatus::status).containsExactly("DOWN", "UP");
        assertThat(snapshot.services()).extracting(ServiceHealthStatus::projectName).containsOnly("Checkout");
    }
}
