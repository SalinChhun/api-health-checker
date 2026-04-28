package com.example.apihealthchecker;

import com.example.apihealthchecker.config.DashboardRefreshProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DashboardRefreshProperties.class)
public class ApiHealthCheckerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiHealthCheckerApplication.class, args);
    }

}
