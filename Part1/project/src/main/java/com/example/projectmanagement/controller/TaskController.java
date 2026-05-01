package com.example.projectmanagement.controller;

import com.example.projectmanagement.dto.request.TaskRequest;
import com.example.projectmanagement.dto.response.TaskResponse;
import com.example.projectmanagement.service.TaskService;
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
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "Manage tasks and their assignments")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Create a new task",
        responses = {
            @ApiResponse(responseCode = "201", description = "Task created",
                content = @Content(schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        return new ResponseEntity<>(taskService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Update an existing task",
        responses = {
            @ApiResponse(responseCode = "200", description = "Task updated",
                content = @Content(schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content)
        }
    )
    public ResponseEntity<TaskResponse> update(
        @Parameter(name = "id", description = "Public identifier of the task", example = "TSK-3f4a12bd")
        @PathVariable("id") String publicId,
        @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.update(publicId, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Get task by id",
        responses = {
            @ApiResponse(responseCode = "200", description = "Task returned",
                content = @Content(schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content)
        }
    )
    public ResponseEntity<TaskResponse> getById(
        @Parameter(name = "id", description = "Public identifier of the task", example = "TSK-3f4a12bd")
        @PathVariable("id") String publicId) {
        return ResponseEntity.ok(taskService.getById(publicId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "List all tasks",
        responses = {
            @ApiResponse(responseCode = "200", description = "Tasks returned",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = TaskResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<List<TaskResponse>> getAll() {
        return ResponseEntity.ok(taskService.getAll());
    }

    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "List tasks for a project",
        responses = {
            @ApiResponse(responseCode = "200", description = "Project tasks returned",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = TaskResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Project not found", content = @Content)
        }
    )
    public ResponseEntity<List<TaskResponse>> getByProject(
        @Parameter(name = "projectId", description = "Public identifier or name of the project", example = "PRJ-6c2d1f93")
        @PathVariable String projectId) {
        return ResponseEntity.ok(taskService.getByProject(projectId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Delete a task",
        responses = {
            @ApiResponse(responseCode = "204", description = "Task deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content)
        }
    )
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "Public identifier of the task", example = "TSK-3f4a12bd")
        @PathVariable("id") String publicId) {
        taskService.delete(publicId);
        return ResponseEntity.noContent().build();
    }
}
