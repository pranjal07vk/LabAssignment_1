
package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET all projects
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET project by ID
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long projectId
    ) {
        return projectService.getProjectById(projectId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET projects by skill
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectBySkill(
            @RequestParam String skill
    ) {
        return ResponseEntity.ok(
                projectService.getProjectBySkill(skill)
        );
    }

    // GET projects owned or joined by a developer
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectByDeveloperId(
            @PathVariable Long developerId
    ) {
        return ResponseEntity.ok(
                projectService.getProjectByDeveloperId(developerId)
        );
    }

    // CREATE project
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request
    ) {
        ProjectResponse response =
                projectService.createProject(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // FULL UPDATE project
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request
    ) {
        return projectService.replaceProject(projectId, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PARTIAL UPDATE project
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody PatchProjectRequest request
    ) {
        return projectService.updateProject(projectId, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Convert invalid related IDs into HTTP 400 responses.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidRequest(
            IllegalArgumentException exception
    ) {
        return ResponseEntity.badRequest()
                .body(exception.getMessage());
    }
}
