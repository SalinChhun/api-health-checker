package com.example.apihealthchecker.project;

import com.example.apihealthchecker.service.MonitoredService;
import com.example.apihealthchecker.service.MonitoredServiceForm;
import com.example.apihealthchecker.service.MonitoredServiceRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final MonitoredServiceRepository monitoredServiceRepository;

    public ProjectService(ProjectRepository projectRepository, MonitoredServiceRepository monitoredServiceRepository) {
        this.projectRepository = projectRepository;
        this.monitoredServiceRepository = monitoredServiceRepository;
    }

    @Transactional(readOnly = true)
    public List<Project> findAllProjects() {
        return projectRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Project findProject(long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public MonitoredService findMonitoredService(long id) {
        return monitoredServiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service " + id + " not found"));
    }

    public Project createProject(ProjectForm form) {
        Project project = new Project();
        apply(project, form);
        return projectRepository.save(project);
    }

    public Project updateProject(long id, ProjectForm form) {
        Project project = findProject(id);
        apply(project, form);
        return projectRepository.save(project);
    }

    public void deleteProject(long id) {
        projectRepository.delete(findProject(id));
    }

    public MonitoredService createService(MonitoredServiceForm form) {
        Project project = findProject(form.getProjectId());
        MonitoredService service = new MonitoredService();
        service.setProject(project);
        apply(service, form);
        return monitoredServiceRepository.save(service);
    }

    public MonitoredService updateService(long id, MonitoredServiceForm form) {
        MonitoredService service = findMonitoredService(id);
        service.setProject(findProject(form.getProjectId()));
        apply(service, form);
        return monitoredServiceRepository.save(service);
    }

    public void deleteService(long id) {
        monitoredServiceRepository.delete(findMonitoredService(id));
    }

    private void apply(Project project, ProjectForm form) {
        project.setName(form.getName().trim());
        project.setDescription(form.getDescription() == null ? null : form.getDescription().trim());
        project.setEnvironment(form.getEnvironment().trim().toUpperCase());
    }

    private void apply(MonitoredService service, MonitoredServiceForm form) {
        service.setName(form.getName().trim());
        service.setBaseUrl(form.getBaseUrl().trim());
        service.setHealthPath(form.getHealthPath().trim());
        service.setActive(form.isActive());
    }
}
