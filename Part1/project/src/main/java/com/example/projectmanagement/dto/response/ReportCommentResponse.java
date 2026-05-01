package com.example.projectmanagement.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Historical comment attached to a project report")
public class ReportCommentResponse {

    @Schema(description = "Timestamp when the comment was recorded", example = "2025-10-03T14:25:00")
    private LocalDateTime timestamp;

    @Schema(description = "Comment text", example = "Updated after sprint review")
    private String text;

    public ReportCommentResponse() {
    }

    public ReportCommentResponse(LocalDateTime timestamp, String text) {
        this.timestamp = timestamp;
        this.text = text;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
