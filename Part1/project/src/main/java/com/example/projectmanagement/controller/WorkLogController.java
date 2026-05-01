package com.example.projectmanagement.controller;

import com.example.projectmanagement.dto.request.WorkLogRequest;
import com.example.projectmanagement.dto.response.WorkLogResponse;
import com.example.projectmanagement.service.WorkLogService;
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
@RequestMapping("/api/work-logs")
@Tag(name = "Work Logs", description = "Track hours worked on tasks")
@SecurityRequirement(name = "bearerAuth")
public class WorkLogController {

    private final WorkLogService workLogService;

    public WorkLogController(WorkLogService workLogService) {
        this.workLogService = workLogService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Create a work log entry",
        responses = {
            @ApiResponse(responseCode = "201", description = "Work log created",
                content = @Content(schema = @Schema(implementation = WorkLogResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<WorkLogResponse> create(@Valid @RequestBody WorkLogRequest request) {
        return new ResponseEntity<>(workLogService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Update a work log entry",
        responses = {
            @ApiResponse(responseCode = "200", description = "Work log updated",
                content = @Content(schema = @Schema(implementation = WorkLogResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Work log not found", content = @Content)
        }
    )
    public ResponseEntity<WorkLogResponse> update(
        @Parameter(name = "id", description = "Public identifier of the work log", example = "LOG-5ab7c321")
        @PathVariable("id") String publicId,
        @Valid @RequestBody WorkLogRequest request) {
        return ResponseEntity.ok(workLogService.update(publicId, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Get work log by id",
        responses = {
            @ApiResponse(responseCode = "200", description = "Work log returned",
                content = @Content(schema = @Schema(implementation = WorkLogResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Work log not found", content = @Content)
        }
    )
    public ResponseEntity<WorkLogResponse> getById(
        @Parameter(name = "id", description = "Public identifier of the work log", example = "LOG-5ab7c321")
        @PathVariable("id") String publicId) {
        return ResponseEntity.ok(workLogService.getById(publicId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "List all work logs",
        responses = {
            @ApiResponse(responseCode = "200", description = "Work logs returned",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = WorkLogResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<List<WorkLogResponse>> getAll() {
        return ResponseEntity.ok(workLogService.getAll());
    }

    @GetMapping("/task/{taskIdentifier}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "List work logs for a task",
        responses = {
            @ApiResponse(responseCode = "200", description = "Work logs returned",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = WorkLogResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content)
        }
    )
    public ResponseEntity<List<WorkLogResponse>> getByTask(
        @Parameter(name = "taskIdentifier", description = "Public identifier or title of the task", example = "TSK-3f4a12bd")
        @PathVariable String taskIdentifier,
        @Parameter(name = "projectName", description = "Optional project name to disambiguate task titles", example = "AlphaProject")
        @RequestParam(value = "projectName", required = false) String projectName) {
        return ResponseEntity.ok(workLogService.getByTask(taskIdentifier, projectName));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Delete a work log",
        responses = {
            @ApiResponse(responseCode = "204", description = "Work log deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Work log not found", content = @Content)
        }
    )
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "Public identifier of the work log", example = "LOG-5ab7c321")
        @PathVariable("id") String publicId) {
        workLogService.delete(publicId);
        return ResponseEntity.noContent().build();
    }
}
