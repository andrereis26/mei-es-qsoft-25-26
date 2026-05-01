package com.example.projectmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Payload to create or update a project")
public class ProjectRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Project name must be alphanumeric")
    @Size(min = 3, max = 120)
    @Schema(description = "Unique alphanumeric project name", example = "AlphaProject")
    private String name;

    @NotNull
    @Future(message = "Deadline must be a future date")
    @Schema(description = "Planned deadline for the project (future date)", example = "2026-01-15")
    private LocalDate deadline;

    @NotNull
    @Positive
    @Schema(description = "Total project budget in the organization's currency", example = "95000.00")
    private BigDecimal budget;

    @NotNull
    @Positive
    @Schema(description = "Hourly billing rate", example = "85.00")
    private BigDecimal hourlyRate;

    @NotNull
    @Positive
    @Schema(description = "Estimated hours required to complete the project", example = "600.0")
    private BigDecimal totalEstimatedHours;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Manager username must be alphanumeric")
    @Size(min = 3, max = 50)
    @Schema(description = "Username of the manager responsible for the project", example = "manager1")
    private String managerUsername;

    public ProjectRequest() {
    }

    public ProjectRequest(String name,
                          LocalDate deadline,
                          BigDecimal budget,
                          BigDecimal hourlyRate,
                          BigDecimal totalEstimatedHours,
                          String managerUsername) {
        this.name = name;
        this.deadline = deadline;
        this.budget = budget;
        this.hourlyRate = hourlyRate;
        this.totalEstimatedHours = totalEstimatedHours;
        this.managerUsername = managerUsername;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getTotalEstimatedHours() {
        return totalEstimatedHours;
    }

    public void setTotalEstimatedHours(BigDecimal totalEstimatedHours) {
        this.totalEstimatedHours = totalEstimatedHours;
    }

    public String getManagerUsername() {
        return managerUsername;
    }

    public void setManagerUsername(String managerUsername) {
        this.managerUsername = managerUsername;
    }
}
