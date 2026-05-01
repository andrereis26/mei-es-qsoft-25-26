package com.example.projectmanagement.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private String publicId;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false)
    private LocalDate deadline;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal budget;

    @Column(name = "hourly_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Column(name = "total_estimated_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalEstimatedHours;

    @Column(name = "total_worked_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalWorkedHours;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manager_id")
    private User manager;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Task> tasks = new HashSet<>();

    protected Project() {
    }

    public Project(Long id,
                   String publicId,
                   String name,
                   LocalDate deadline,
                   BigDecimal budget,
                   BigDecimal hourlyRate,
                   BigDecimal totalEstimatedHours,
                   BigDecimal totalWorkedHours,
                   User manager) {
        this.id = id;
        this.publicId = publicId;
        this.name = name;
        this.deadline = deadline;
        this.budget = budget;
        this.hourlyRate = hourlyRate;
        this.totalEstimatedHours = totalEstimatedHours;
        this.totalWorkedHours = totalWorkedHours;
        this.manager = manager;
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

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }

    public Set<Task> getTasks() {
        return tasks;
    }

    public void setTasks(Set<Task> tasks) {
        this.tasks = tasks;
    }
}
