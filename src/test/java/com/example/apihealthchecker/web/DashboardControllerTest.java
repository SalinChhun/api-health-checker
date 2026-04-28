package com.example.apihealthchecker.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.apihealthchecker.health.DashboardSnapshot;
import com.example.apihealthchecker.health.HealthCheckService;
import com.example.apihealthchecker.health.ProjectHealthGroup;
import com.example.apihealthchecker.health.ServiceHealthStatus;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private HealthCheckService healthCheckService;

    @InjectMocks
    private DashboardController dashboardController;

    @Test
    void servesDashboardPageAndJson() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(dashboardController).build();

        DashboardSnapshot snapshot = new DashboardSnapshot(
                Instant.parse("2026-04-28T08:00:00Z"),
                30000,
                1,
                1,
                0,
                List.of(new ServiceHealthStatus(
                        1L,
                        "API Platform",
                        "Payment Service",
                        "http://payment-service:8081/actuator/health",
                        "UP",
                        200,
                        25,
                        "Actuator responded",
                        Instant.parse("2026-04-28T08:00:00Z"))),
                List.of(new ProjectHealthGroup(
                        1L,
                        "API Platform",
                        List.of(new ServiceHealthStatus(
                                1L,
                                "API Platform",
                                "Payment Service",
                                "http://payment-service:8081/actuator/health",
                                "UP",
                                200,
                                25,
                                "Actuator responded",
                                Instant.parse("2026-04-28T08:00:00Z"))))));

        when(healthCheckService.getDashboardSnapshot()).thenReturn(snapshot);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"));

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalServices").value(1))
                .andExpect(jsonPath("$.services[0].name").value("Payment Service"))
                .andExpect(jsonPath("$.services[0].up").value(true));
    }
}
