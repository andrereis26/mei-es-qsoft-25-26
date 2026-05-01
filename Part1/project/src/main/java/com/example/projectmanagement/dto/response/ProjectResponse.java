package com.example.projectmanagement.dto.response;

import com.example.projectmanagement.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Project representation returned by the API")
public class ProjectResponse {

    @Schema(description = "Public identifier of the project", example = "PRJ-6c2d1f93")
    private String id;

    @Schema(description = "Project name", example = "AlphaProject")
    private String name;

    @Schema(description = "Deadline for the project", example = "2026-01-15")
    private LocalDate deadline;

    @Schema(description = "Total allocated budget", example = "75000.00")
    private BigDecimal budget;

    @Schema(description = "Hourly rate used for cost calculations", example = "80.00")
    private BigDecimal hourlyRate;

    @Schema(description = "Estimated hours to complete the project", example = "500.0")
    private BigDecimal totalEstimatedHours;

    @Schema(description = "Hours logged across all tasks", example = "120.0")
    private BigDecimal totalWorkedHours;

    @Schema(description = "Manager responsible for the project")
    private UserResponse manager;

    @Schema(description = "Remaining budget based on work logs", example = "64200.00")
    private BigDecimal remainingBudget;

    @Schema(description = "Indicates whether the project exceeded its allocated budget", example = "false")
    private boolean overBudget;

    public ProjectResponse() {
    }

    public ProjectResponse(String id,
                           String name,
                           LocalDate deadline,
                           BigDecimal budget,
                           BigDecimal hourlyRate,
                           BigDecimal totalEstimatedHours,
                           BigDecimal totalWorkedHours,
                           UserResponse manager,
                           BigDecimal remainingBudget,
                           boolean overBudget) {
        this.id = id;
        this.name = name;
        this.deadline = deadline;
        this.budget = budget;
        this.hourlyRate = hourlyRate;
        this.totalEstimatedHours = totalEstimatedHours;
        this.totalWorkedHours = totalWorkedHours;
        this.manager = manager;
        this.remainingBudget = remainingBudget;
        this.overBudget = overBudget;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public BigDecimal getTotalWorkedHours() {
        return totalWorkedHours;
    }

    public void setTotalWorkedHours(BigDecimal totalWorkedHours) {
        this.totalWorkedHours = totalWorkedHours;
    }

    public UserResponse getManager() {
        return manager;
    }

    public void setManager(UserResponse manager) {
        this.manager = manager;
    }

    public BigDecimal getRemainingBudget() {
        return remainingBudget;
    }

    public void setRemainingBudget(BigDecimal remainingBudget) {
        this.remainingBudget = remainingBudget;
    }

    public boolean isOverBudget() {
        return overBudget;
    }

    public void setOverBudget(boolean overBudget) {
        this.overBudget = overBudget;
    }
}
