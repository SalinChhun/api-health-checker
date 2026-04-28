package com.example.apihealthchecker.web;

import com.example.apihealthchecker.project.Project;
import com.example.apihealthchecker.project.ProjectForm;
import com.example.apihealthchecker.project.ProjectService;
import com.example.apihealthchecker.service.MonitoredService;
import com.example.apihealthchecker.service.MonitoredServiceForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final ProjectService projectService;

    public AdminController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @ModelAttribute("projects")
    public java.util.List<Project> projects() {
        return projectService.findAllProjects();
    }

    @GetMapping("/admin")
    public String adminHome(Model model) {
        java.util.List<Project> projects = projectService.findAllProjects();
        model.addAttribute("projectForm", new ProjectForm());
        MonitoredServiceForm serviceForm = new MonitoredServiceForm();
        if (!projects.isEmpty()) {
            serviceForm.setProjectId(projects.get(0).getId());
        }
        model.addAttribute("serviceForm", serviceForm);
        model.addAttribute("projectEditing", null);
        model.addAttribute("serviceEditing", null);
        return "admin";
    }

    @GetMapping("/admin/projects/{id}/edit")
    public String editProject(@PathVariable long id, Model model) {
        Project project = projectService.findProject(id);
        ProjectForm form = new ProjectForm();
        form.setName(project.getName());
        form.setDescription(project.getDescription());
        form.setEnvironment(project.getEnvironment());

        model.addAttribute("projectForm", form);
        model.addAttribute("serviceForm", new MonitoredServiceForm());
        model.addAttribute("projectEditing", project);
        model.addAttribute("serviceEditing", null);
        return "admin";
    }

    @GetMapping("/admin/services/{id}/edit")
    public String editService(@PathVariable long id, Model model) {
        MonitoredService service = projectService.findMonitoredService(id);
        MonitoredServiceForm form = new MonitoredServiceForm();
        form.setProjectId(service.getProject().getId());
        form.setName(service.getName());
        form.setBaseUrl(service.getBaseUrl());
        form.setHealthPath(service.getHealthPath());
        form.setActive(service.isActive());

        model.addAttribute("projectForm", new ProjectForm());
        model.addAttribute("serviceForm", form);
        model.addAttribute("projectEditing", null);
        model.addAttribute("serviceEditing", service);
        return "admin";
    }

    @PostMapping("/admin/projects")
    public String createProject(
            @Valid @ModelAttribute("projectForm") ProjectForm projectForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("serviceForm", new MonitoredServiceForm());
            model.addAttribute("projectEditing", null);
            model.addAttribute("serviceEditing", null);
            return "admin";
        }
        projectService.createProject(projectForm);
        redirectAttributes.addFlashAttribute("message", "Project created");
        return "redirect:/admin";
    }

    @PostMapping("/admin/projects/{id}")
    public String updateProject(
            @PathVariable long id,
            @Valid @ModelAttribute("projectForm") ProjectForm projectForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("serviceForm", new MonitoredServiceForm());
            model.addAttribute("projectEditing", projectService.findProject(id));
            model.addAttribute("serviceEditing", null);
            return "admin";
        }
        projectService.updateProject(id, projectForm);
        redirectAttributes.addFlashAttribute("message", "Project updated");
        return "redirect:/admin";
    }

    @PostMapping("/admin/projects/{id}/delete")
    public String deleteProject(@PathVariable long id, RedirectAttributes redirectAttributes) {
        projectService.deleteProject(id);
        redirectAttributes.addFlashAttribute("message", "Project deleted");
        return "redirect:/admin";
    }

    @PostMapping("/admin/services")
    public String createService(
            @Valid @ModelAttribute("serviceForm") MonitoredServiceForm serviceForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("projectForm", new ProjectForm());
            model.addAttribute("projectEditing", null);
            model.addAttribute("serviceEditing", null);
            return "admin";
        }
        projectService.createService(serviceForm);
        redirectAttributes.addFlashAttribute("message", "Service created");
        return "redirect:/admin";
    }

    @PostMapping("/admin/services/{id}")
    public String updateService(
            @PathVariable long id,
            @Valid @ModelAttribute("serviceForm") MonitoredServiceForm serviceForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("projectForm", new ProjectForm());
            model.addAttribute("projectEditing", null);
            model.addAttribute("serviceEditing", projectService.findMonitoredService(id));
            return "admin";
        }
        projectService.updateService(id, serviceForm);
        redirectAttributes.addFlashAttribute("message", "Service updated");
        return "redirect:/admin";
    }

    @PostMapping("/admin/services/{id}/delete")
    public String deleteService(@PathVariable long id, RedirectAttributes redirectAttributes) {
        projectService.deleteService(id);
        redirectAttributes.addFlashAttribute("message", "Service deleted");
        return "redirect:/admin";
    }
}
