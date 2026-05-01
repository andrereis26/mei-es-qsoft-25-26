package com.example.projectmanagement.model;

import com.example.projectmanagement.model.enums.TaskStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private String publicId;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(name = "estimated_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedHours;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status;

    @Column(name = "total_logged_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalLoggedHours;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigned_employee_id")
    private User assignedEmployee;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkLog> workLogs = new HashSet<>();

    protected Task() {
    }

    public Task(Long id,
                String publicId,
                String title,
                BigDecimal estimatedHours,
                TaskStatus status,
                BigDecimal totalLoggedHours,
                Project project,
                User assignedEmployee) {
        this.id = id;
        this.publicId = publicId;
        this.title = title;
        this.estimatedHours = estimatedHours;
        this.status = status;
        this.totalLoggedHours = totalLoggedHours;
        this.project = project;
        this.assignedEmployee = assignedEmployee;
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

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public User getAssignedEmployee() {
        return assignedEmployee;
    }

    public void setAssignedEmployee(User assignedEmployee) {
        this.assignedEmployee = assignedEmployee;
    }

    public Set<WorkLog> getWorkLogs() {
        return workLogs;
    }

    public void setWorkLogs(Set<WorkLog> workLogs) {
        this.workLogs = workLogs;
    }
}
