package com.example.apihealthchecker.web;

import com.example.apihealthchecker.project.Project;
import com.example.apihealthchecker.project.ProjectForm;
import com.example.apihealthchecker.project.ProjectService;
import com.example.apihealthchecker.service.MonitoredService;
import com.example.apihealthchecker.service.MonitoredServiceForm;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProjectApiController {

    private final ProjectService projectService;

    public ProjectApiController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/projects")
    public List<Project> projects() {
        return projectService.findAllProjects();
    }

    @PostMapping("/projects")
    public Project createProject(@Valid @RequestBody ProjectForm form) {
        return projectService.createProject(form);
    }

    @PutMapping("/projects/{id}")
    public Project updateProject(@PathVariable long id, @Valid @RequestBody ProjectForm form) {
        return projectService.updateProject(id, form);
    }

    @DeleteMapping("/projects/{id}")
    public void deleteProject(@PathVariable long id) {
        projectService.deleteProject(id);
    }

    @PostMapping("/services")
    public MonitoredService createService(@Valid @RequestBody MonitoredServiceForm form) {
        return projectService.createService(form);
    }

    @PutMapping("/services/{id}")
    public MonitoredService updateService(@PathVariable long id, @Valid @RequestBody MonitoredServiceForm form) {
        return projectService.updateService(id, form);
    }

    @DeleteMapping("/services/{id}")
    public void deleteService(@PathVariable long id) {
        projectService.deleteService(id);
    }
}
