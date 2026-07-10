package com.indra.portfolio.controller;

import com.indra.portfolio.dto.ApiResponse;
import com.indra.portfolio.dto.ProjectRequestDTO;
import com.indra.portfolio.model.Project;
import com.indra.portfolio.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Portfolio projects shown on the website")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    @Operation(summary = "Get all projects (public)")
    public ResponseEntity<ApiResponse<List<Project>>> getAllProjects() {
        return ResponseEntity.ok(ApiResponse.success("Fetched successfully", projectService.getAllProjects()));
    }

    @GetMapping("/featured")
    @Operation(summary = "Get only featured projects (public)")
    public ResponseEntity<ApiResponse<List<Project>>> getFeaturedProjects() {
        return ResponseEntity.ok(ApiResponse.success("Fetched successfully", projectService.getFeaturedProjects()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single project by id (public)")
    public ResponseEntity<ApiResponse<Project>> getProject(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Fetched successfully", projectService.getProjectById(id)));
    }

    @PostMapping
    @Operation(summary = "[Admin] Create a new project, requires X-Admin-Key header")
    public ResponseEntity<ApiResponse<Project>> createProject(@Valid @RequestBody ProjectRequestDTO dto) {
        Project created = projectService.createProject(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Project created successfully", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "[Admin] Update a project, requires X-Admin-Key header")
    public ResponseEntity<ApiResponse<Project>> updateProject(@PathVariable String id,
                                                               @Valid @RequestBody ProjectRequestDTO dto) {
        Project updated = projectService.updateProject(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Project updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "[Admin] Delete a project, requires X-Admin-Key header")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable String id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.success("Project deleted successfully", null));
    }
}
