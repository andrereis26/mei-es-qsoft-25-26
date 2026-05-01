package com.example.projectmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload to create or update a project report")
public class ReportRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Project name must be alphanumeric")
    @Size(min = 3, max = 120)
    @Schema(description = "Name of the project whose metrics are included in the report", example = "AlphaProject")
    private String projectName;

    @Size(max = 500)
    @Schema(description = "Optional contextual comment to append to the report", example = "Sprint 5 review notes")
    private String comment;

    public ReportRequest() {
    }

    public ReportRequest(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
