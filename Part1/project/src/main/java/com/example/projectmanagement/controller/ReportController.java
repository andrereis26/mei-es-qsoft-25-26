package com.example.projectmanagement.controller;

import com.example.projectmanagement.dto.request.ReportRequest;
import com.example.projectmanagement.dto.response.ReportResponse;
import com.example.projectmanagement.service.ReportService;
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
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Generate and manage project reports")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Create a report for a project",
        responses = {
            @ApiResponse(responseCode = "201", description = "Report created",
                content = @Content(schema = @Schema(implementation = ReportResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<ReportResponse> create(@Valid @RequestBody ReportRequest request) {
        return new ResponseEntity<>(reportService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{projectIdentifier}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Update report metrics for a project",
        responses = {
            @ApiResponse(responseCode = "200", description = "Report updated",
                content = @Content(schema = @Schema(implementation = ReportResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Report not found", content = @Content)
        }
    )
    public ResponseEntity<ReportResponse> update(
        @Parameter(name = "projectIdentifier", description = "Public identifier or name of the project", example = "PRJ-6c2d1f93")
        @PathVariable String projectIdentifier,
        @Valid @RequestBody ReportRequest request) {
        return ResponseEntity.ok(reportService.updateByProject(projectIdentifier, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Get report by id",
        responses = {
            @ApiResponse(responseCode = "200", description = "Report returned",
                content = @Content(schema = @Schema(implementation = ReportResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Report not found", content = @Content)
        }
    )
    public ResponseEntity<ReportResponse> getById(
        @Parameter(name = "id", description = "Public identifier of the report", example = "REP-4cd29fab")
        @PathVariable("id") String publicId) {
        return ResponseEntity.ok(reportService.getById(publicId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "List all reports",
        responses = {
            @ApiResponse(responseCode = "200", description = "Reports returned",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReportResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
        }
    )
    public ResponseEntity<List<ReportResponse>> getAll() {
        return ResponseEntity.ok(reportService.getAll());
    }

    @GetMapping("/project/{projectIdentifier}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @Operation(
        summary = "Get report for a project",
        responses = {
            @ApiResponse(responseCode = "200", description = "Report returned",
                content = @Content(schema = @Schema(implementation = ReportResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Report not found", content = @Content)
        }
    )
    public ResponseEntity<ReportResponse> getByProject(
        @Parameter(name = "projectIdentifier", description = "Public identifier or name of the project", example = "PRJ-6c2d1f93")
        @PathVariable String projectIdentifier) {
        return ResponseEntity.ok(reportService.getByProject(projectIdentifier));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(
        summary = "Delete a report",
        responses = {
            @ApiResponse(responseCode = "204", description = "Report deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Report not found", content = @Content)
        }
    )
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "Public identifier of the report", example = "REP-4cd29fab")
        @PathVariable("id") String publicId) {
        reportService.delete(publicId);
        return ResponseEntity.noContent().build();
    }
}
