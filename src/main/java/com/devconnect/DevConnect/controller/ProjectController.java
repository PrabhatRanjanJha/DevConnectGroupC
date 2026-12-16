package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.ProjectMemberRequest;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/{projectId}/members")
    public ResponseEntity<List<ProjectMember>> getProjectMembers(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectMembers(projectId));
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<ProjectMember> addProjectMember(
            @PathVariable Long projectId,
            @RequestBody ProjectMemberRequest request
    ) {
        ProjectMember member = projectService.addProjectMember(
            projectId,
            request.developerId(),
            request.role()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(member);
    }

    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {

        List<Project> projects = projectService.getAllProjects();
        return ResponseEntity.status(HttpStatus.OK).body(projects);


    }

    @GetMapping("/{projectId}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long projectId) {
        Project project = projectService.getProjectById(projectId);
        return ResponseEntity.ok(project);

    }

    @GetMapping("/search")
    public ResponseEntity<List<Project>> getProjectBySkill(@RequestParam String skill) {
        List<Project> projects = projectService.getProjectBySkill(skill);
        return ResponseEntity.status(HttpStatus.OK).body(projects);
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<Project>> getProjectByDeveloperId(@PathVariable Long developerId) {
        List<Project> projects = projectService.getProjectByDeveloperId(developerId);
        return ResponseEntity.status(HttpStatus.OK).body(projects);
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {
        Project newProject = projectService.createProject(project);
        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);

    }

    @PutMapping("/{projectId}")
    public ResponseEntity<Project> replaceProject(@PathVariable Long projectId,
                                                  @RequestBody Project project) {
        Project newProject = projectService.replaceProject(projectId, project);
        return ResponseEntity.ok(newProject);
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<Project> updateProject(@PathVariable Long projectId,
                                                 @RequestBody Map<String, Object> updatedValues) {
        Project newProject = projectService.updateProject(projectId, updatedValues);
        return ResponseEntity.ok(newProject);

    }



}
