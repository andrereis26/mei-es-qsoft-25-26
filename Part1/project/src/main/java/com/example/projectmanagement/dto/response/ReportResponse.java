package com.example.projectmanagement.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Project report returned by the API")
public class ReportResponse {

    @Schema(description = "Public identifier of the report", example = "RPT-4b1c2d3e")
    private String id;

    @Schema(description = "Project summary included in the report")
    private ProjectResponse project;

    @Schema(description = "Total estimated hours for the project", example = "500.0")
    private BigDecimal totalEstimatedHours;

    @Schema(description = "Total hours logged across all tasks", example = "210.0")
    private BigDecimal totalWorkedHours;

    @Schema(description = "Remaining budget after factoring logged hours", example = "42000.00")
    private BigDecimal remainingBudget;

    @Schema(description = "Whether the project is currently over budget", example = "false")
    private boolean overBudget;

    @Schema(description = "Ordered list of report comments")
    private List<ReportCommentResponse> comments;

    public ReportResponse() {
    }

    public ReportResponse(String id,
                          ProjectResponse project,
                          BigDecimal totalEstimatedHours,
                          BigDecimal totalWorkedHours,
                          BigDecimal remainingBudget,
                          boolean overBudget,
                          List<ReportCommentResponse> comments) {
        this.id = id;
        this.project = project;
        this.totalEstimatedHours = totalEstimatedHours;
        this.totalWorkedHours = totalWorkedHours;
        this.remainingBudget = remainingBudget;
        this.overBudget = overBudget;
        this.comments = comments;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ProjectResponse getProject() {
        return project;
    }

    public void setProject(ProjectResponse project) {
        this.project = project;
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

    public List<ReportCommentResponse> getComments() {
        return comments;
    }

    public void setComments(List<ReportCommentResponse> comments) {
        this.comments = comments;
    }
}
