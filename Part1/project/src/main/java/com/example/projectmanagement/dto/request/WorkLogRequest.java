package com.example.projectmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Payload to create or update a work log entry")
public class WorkLogRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Task title must be alphanumeric")
    @Size(min = 3, max = 120)
    @Schema(description = "Title of the task being logged", example = "DesignPhase")
    private String taskTitle;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Project name must be alphanumeric")
    @Size(min = 3, max = 120)
    @Schema(description = "Name of the project the task belongs to", example = "AlphaProject")
    private String projectName;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Employee username must be alphanumeric")
    @Size(min = 3, max = 50)
    @Schema(description = "Username of the employee logging hours", example = "employee1")
    private String employeeUsername;

    @NotNull
    @Schema(description = "Date the work happened", example = "2025-10-03")
    private LocalDate date;

    @NotNull
    @Positive
    @Schema(description = "Number of hours worked", example = "6.0")
    private BigDecimal hoursWorked;

    public WorkLogRequest() {
    }

    public WorkLogRequest(String taskTitle,
                          String projectName,
                          String employeeUsername,
                          LocalDate date,
                          BigDecimal hoursWorked) {
        this.taskTitle = taskTitle;
        this.projectName = projectName;
        this.employeeUsername = employeeUsername;
        this.date = date;
        this.hoursWorked = hoursWorked;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getEmployeeUsername() {
        return employeeUsername;
    }

    public void setEmployeeUsername(String employeeUsername) {
        this.employeeUsername = employeeUsername;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(BigDecimal hoursWorked) {
        this.hoursWorked = hoursWorked;
    }
}
