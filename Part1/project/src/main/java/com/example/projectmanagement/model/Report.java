package com.example.projectmanagement.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private String publicId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", unique = true)
    private Project project;

    @Column(name = "total_estimated_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalEstimatedHours;

    @Column(name = "total_worked_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalWorkedHours;

    @Column(name = "remaining_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal remainingBudget;

    @Column(name = "over_budget", nullable = false)
    private boolean overBudget;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "report_comments", joinColumns = @JoinColumn(name = "report_id"))
    @OrderBy("comment_timestamp ASC")
    private List<ReportComment> comments = new ArrayList<>();

    protected Report() {
    }

    public Report(Long id,
                  String publicId,
                  Project project,
                  BigDecimal totalEstimatedHours,
                  BigDecimal totalWorkedHours,
                  BigDecimal remainingBudget,
                  boolean overBudget,
                  List<ReportComment> comments) {
        this.id = id;
        this.publicId = publicId;
        this.project = project;
        this.totalEstimatedHours = totalEstimatedHours;
        this.totalWorkedHours = totalWorkedHours;
        this.remainingBudget = remainingBudget;
        this.overBudget = overBudget;
        if (comments != null) {
            this.comments = comments;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPublicId() {
        return publicId;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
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

    public List<ReportComment> getComments() {
        return comments;
    }

    public void setComments(List<ReportComment> comments) {
        this.comments = comments;
    }

    public void addComment(ReportComment comment) {
        this.comments.add(comment);
    }
}
