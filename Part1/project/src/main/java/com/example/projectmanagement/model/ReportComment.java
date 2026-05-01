package com.example.projectmanagement.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDateTime;

@Embeddable
public class ReportComment {

    @Column(name = "comment_timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "comment_text", nullable = false, length = 500)
    private String text;

    protected ReportComment() {
    }

    public ReportComment(LocalDateTime timestamp, String text) {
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
