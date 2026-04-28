package com.example.apihealthchecker.service;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredServiceRepository extends JpaRepository<MonitoredService, Long> {

    @EntityGraph(attributePaths = "project")
    List<MonitoredService> findByActiveTrueOrderByProjectNameAscNameAsc();
}
