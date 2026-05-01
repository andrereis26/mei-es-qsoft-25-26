package com.example.projectmanagement.dto.response;

import com.example.projectmanagement.model.enums.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Task representation returned by the API")
public class TaskResponse {

    @Schema(description = "Public identifier of the task", example = "TSK-0f4e21bb")
    private String id;

    @Schema(description = "Task title", example = "DesignPhase")
    private String title;

    @Schema(description = "Estimated hours to complete the task", example = "160.0")
    private BigDecimal estimatedHours;

    @Schema(description = "Current status of the task", example = "IN_PROGRESS")
    private TaskStatus status;

    @Schema(description = "Hours logged for the task", example = "42.0")
    private BigDecimal totalLoggedHours;

    @Schema(description = "Project the task belongs to")
    private ProjectResponse project;

    @Schema(description = "Employee assigned to the task")
    private UserResponse assignedEmployee;

    public TaskResponse() {
    }

    public TaskResponse(String id,
                        String title,
                        BigDecimal estimatedHours,
                        TaskStatus status,
                        BigDecimal totalLoggedHours,
                        ProjectResponse project,
                        UserResponse assignedEmployee) {
        this.id = id;
        this.title = title;
        this.estimatedHours = estimatedHours;
        this.status = status;
        this.totalLoggedHours = totalLoggedHours;
        this.project = project;
        this.assignedEmployee = assignedEmployee;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public BigDecimal getTotalLoggedHours() {
        return totalLoggedHours;
    }

    public void setTotalLoggedHours(BigDecimal totalLoggedHours) {
        this.totalLoggedHours = totalLoggedHours;
    }

    public ProjectResponse getProject() {
        return project;
    }

    public void setProject(ProjectResponse project) {
        this.project = project;
    }

    public UserResponse getAssignedEmployee() {
        return assignedEmployee;
    }

    public void setAssignedEmployee(UserResponse assignedEmployee) {
        this.assignedEmployee = assignedEmployee;
    }
}
