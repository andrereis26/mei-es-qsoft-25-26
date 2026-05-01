package com.example.projectmanagement.dto.request;

import com.example.projectmanagement.model.enums.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Payload to create or update a task")
public class TaskRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Task title must be alphanumeric")
    @Size(min = 3, max = 120)
    @Schema(description = "Unique alphanumeric title for the task", example = "DesignPhase")
    private String title;

    @NotNull
    @Positive
    @Schema(description = "Estimated hours required to complete the task", example = "160.0")
    private BigDecimal estimatedHours;

    @NotNull
    @Schema(description = "Current task status", example = "IN_PROGRESS")
    private TaskStatus status;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Project name must be alphanumeric")
    @Size(min = 3, max = 120)
    @Schema(description = "Name of the project the task belongs to", example = "AlphaProject")
    private String projectName;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Employee username must be alphanumeric")
    @Size(min = 3, max = 50)
    @Schema(description = "Username of the employee assigned to the task", example = "employee1")
    private String assignedEmployeeUsername;

    public TaskRequest() {
    }

    public TaskRequest(String title,
                       BigDecimal estimatedHours,
                       TaskStatus status,
                       String projectName,
                       String assignedEmployeeUsername) {
        this.title = title;
        this.estimatedHours = estimatedHours;
        this.status = status;
        this.projectName = projectName;
        this.assignedEmployeeUsername = assignedEmployeeUsername;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(BigDecimal estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getAssignedEmployeeUsername() {
        return assignedEmployeeUsername;
    }

    public void setAssignedEmployeeUsername(String assignedEmployeeUsername) {
        this.assignedEmployeeUsername = assignedEmployeeUsername;
    }
}
