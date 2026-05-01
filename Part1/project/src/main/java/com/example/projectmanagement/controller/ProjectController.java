package com.example.projectmanagement.controller;

import com.example.projectmanagement.dto.request.ProjectRequest;
import com.example.projectmanagement.dto.response.ProjectResponse;
import com.example.projectmanagement.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Manage projects and their budgets")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Create a new project",
        responses = {
            @ApiResponse(responseCode = "201", description = "Project created",
                content = @Content(schema = @Schema(implementation = ProjectResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) {
        return new ResponseEntity<>(projectService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Update an existing project",
        responses = {
            @ApiResponse(responseCode = "200", description = "Project updated",
                content = @Content(schema = @Schema(implementation = ProjectResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Project not found", content = @Content)
        }
    )
    public ResponseEntity<ProjectResponse> update(
        @Parameter(name = "id", description = "Public identifier of the project", example = "PRJ-6c2d1f93")
        @PathVariable("id") String publicId,
        @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.update(publicId, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Get project by id",
        responses = {
            @ApiResponse(responseCode = "200", description = "Project returned",
                content = @Content(schema = @Schema(implementation = ProjectResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Project not found", content = @Content)
        }
    )
    public ResponseEntity<ProjectResponse> getById(
        @Parameter(name = "id", description = "Public identifier of the project", example = "PRJ-6c2d1f93")
        @PathVariable("id") String publicId) {
        return ResponseEntity.ok(projectService.getById(publicId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "List all projects",
        responses = {
            @ApiResponse(responseCode = "200", description = "Projects returned",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProjectResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<List<ProjectResponse>> getAll() {
        return ResponseEntity.ok(projectService.getAll());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Delete a project",
        responses = {
            @ApiResponse(responseCode = "204", description = "Project deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Project not found", content = @Content)
        }
    )
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "Public identifier of the project", example = "PRJ-6c2d1f93")
        @PathVariable("id") String publicId) {
        projectService.delete(publicId);
        return ResponseEntity.noContent().build();
    }
}
