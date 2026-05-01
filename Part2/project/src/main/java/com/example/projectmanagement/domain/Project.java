package com.example.projectmanagement.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Project.
 */
@Entity
@Table(name = "project")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Project implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "public_id", nullable = false, unique = true)
    private String publicId;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[A-Za-z0-9_-]+$")
    @Column(name = "name", length = 120, nullable = false, unique = true)
    private String name;

    @NotNull
    @Column(name = "deadline", nullable = false)
    private LocalDate deadline;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "budget", precision = 21, scale = 2, nullable = false)
    private BigDecimal budget;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "hourly_rate", precision = 21, scale = 2, nullable = false)
    private BigDecimal hourlyRate;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "total_estimated_hours", precision = 21, scale = 2, nullable = false)
    private BigDecimal totalEstimatedHours;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "total_worked_hours", precision = 21, scale = 2, nullable = false)
    private BigDecimal totalWorkedHours;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "workLogs", "assignedEmployee", "project" }, allowSetters = true)
    private Set<Task> tasks = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User manager;

    @JsonIgnoreProperties(value = { "project", "comments" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Report report;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Project id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPublicId() {
        return this.publicId;
    }

    public Project publicId(String publicId) {
        this.setPublicId(publicId);
        return this;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public String getName() {
        return this.name;
    }

    public Project name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDeadline() {
        return this.deadline;
    }

    public Project deadline(LocalDate deadline) {
        this.setDeadline(deadline);
        return this;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public BigDecimal getBudget() {
        return this.budget;
    }

    public Project budget(BigDecimal budget) {
        this.setBudget(budget);
        return this;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public BigDecimal getHourlyRate() {
        return this.hourlyRate;
    }

    public Project hourlyRate(BigDecimal hourlyRate) {
        this.setHourlyRate(hourlyRate);
        return this;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getTotalEstimatedHours() {
        return this.totalEstimatedHours;
    }

    public Project totalEstimatedHours(BigDecimal totalEstimatedHours) {
        this.setTotalEstimatedHours(totalEstimatedHours);
        return this;
    }

    public void setTotalEstimatedHours(BigDecimal totalEstimatedHours) {
        this.totalEstimatedHours = totalEstimatedHours;
    }

    public BigDecimal getTotalWorkedHours() {
        return this.totalWorkedHours;
    }

    public Project totalWorkedHours(BigDecimal totalWorkedHours) {
        this.setTotalWorkedHours(totalWorkedHours);
        return this;
    }

    public void setTotalWorkedHours(BigDecimal totalWorkedHours) {
        this.totalWorkedHours = totalWorkedHours;
    }

    public Set<Task> getTasks() {
        return this.tasks;
    }

    public void setTasks(Set<Task> tasks) {
        if (this.tasks != null) {
            this.tasks.forEach(i -> i.setProject(null));
        }
        if (tasks != null) {
            tasks.forEach(i -> i.setProject(this));
        }
        this.tasks = tasks;
    }

    public Project tasks(Set<Task> tasks) {
        this.setTasks(tasks);
        return this;
    }

    public Project addTasks(Task task) {
        this.tasks.add(task);
        task.setProject(this);
        return this;
    }

    public Project removeTasks(Task task) {
        this.tasks.remove(task);
        task.setProject(null);
        return this;
    }

    public User getManager() {
        return this.manager;
    }

    public void setManager(User user) {
        this.manager = user;
    }

    public Project manager(User user) {
        this.setManager(user);
        return this;
    }

    public Report getReport() {
        return this.report;
    }

    public void setReport(Report report) {
        if (this.report != null) {
            this.report.setProject(null);
        }
        if (report != null) {
            report.setProject(this);
        }
        this.report = report;
    }

    public Project report(Report report) {
        this.setReport(report);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Project)) {
            return false;
        }
        return getId() != null && getId().equals(((Project) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Project{" +
            "id=" + getId() +
            ", publicId='" + getPublicId() + "'" +
            ", name='" + getName() + "'" +
            ", deadline='" + getDeadline() + "'" +
            ", budget=" + getBudget() +
            ", hourlyRate=" + getHourlyRate() +
            ", totalEstimatedHours=" + getTotalEstimatedHours() +
            ", totalWorkedHours=" + getTotalWorkedHours() +
            "}";
    }
}
