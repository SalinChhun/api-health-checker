package com.example.apihealthchecker.config;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dashboard")
public class DashboardRefreshProperties {

    private Duration timeout = Duration.ofSeconds(3);
    private Duration refreshInterval = Duration.ofSeconds(30);
    private List<String> visibleEnvironments = new ArrayList<>();

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public Duration getRefreshInterval() {
        return refreshInterval;
    }

    public void setRefreshInterval(Duration refreshInterval) {
        this.refreshInterval = refreshInterval;
    }

    public List<String> getVisibleEnvironments() {
        return visibleEnvironments;
    }

    public void setVisibleEnvironments(List<String> visibleEnvironments) {
        this.visibleEnvironments = visibleEnvironments;
    }
}
