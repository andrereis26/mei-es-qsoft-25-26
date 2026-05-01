package com.example.projectmanagement.domain;

import com.example.projectmanagement.domain.enumeration.TaskStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Task.
 */
@Entity
@Table(name = "task")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Task implements Serializable {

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
    @Column(name = "title", length = 120, nullable = false)
    private String title;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "estimated_hours", precision = 21, scale = 2, nullable = false)
    private BigDecimal estimatedHours;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TaskStatus status;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "total_logged_hours", precision = 21, scale = 2, nullable = false)
    private BigDecimal totalLoggedHours;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "employee", "task" }, allowSetters = true)
    private Set<WorkLog> workLogs = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User assignedEmployee;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "tasks", "manager", "report" }, allowSetters = true)
    private Project project;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Task id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPublicId() {
        return this.publicId;
    }

    public Task publicId(String publicId) {
        this.setPublicId(publicId);
        return this;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public String getTitle() {
        return this.title;
    }

    public Task title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getEstimatedHours() {
        return this.estimatedHours;
    }

    public Task estimatedHours(BigDecimal estimatedHours) {
        this.setEstimatedHours(estimatedHours);
        return this;
    }

    public void setEstimatedHours(BigDecimal estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public TaskStatus getStatus() {
        return this.status;
    }

    public Task status(TaskStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalLoggedHours() {
        return this.totalLoggedHours;
    }

    public Task totalLoggedHours(BigDecimal totalLoggedHours) {
        this.setTotalLoggedHours(totalLoggedHours);
        return this;
    }

    public void setTotalLoggedHours(BigDecimal totalLoggedHours) {
        this.totalLoggedHours = totalLoggedHours;
    }

    public Set<WorkLog> getWorkLogs() {
        return this.workLogs;
    }

    public void setWorkLogs(Set<WorkLog> workLogs) {
        if (this.workLogs != null) {
            this.workLogs.forEach(i -> i.setTask(null));
        }
        if (workLogs != null) {
            workLogs.forEach(i -> i.setTask(this));
        }
        this.workLogs = workLogs;
    }

    public Task workLogs(Set<WorkLog> workLogs) {
        this.setWorkLogs(workLogs);
        return this;
    }

    public Task addWorkLogs(WorkLog workLog) {
        this.workLogs.add(workLog);
        workLog.setTask(this);
        return this;
    }

    public Task removeWorkLogs(WorkLog workLog) {
        this.workLogs.remove(workLog);
        workLog.setTask(null);
        return this;
    }

    public User getAssignedEmployee() {
        return this.assignedEmployee;
    }

    public void setAssignedEmployee(User user) {
        this.assignedEmployee = user;
    }

    public Task assignedEmployee(User user) {
        this.setAssignedEmployee(user);
        return this;
    }

    public Project getProject() {
        return this.project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Task project(Project project) {
        this.setProject(project);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Task)) {
            return false;
        }
        return getId() != null && getId().equals(((Task) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Task{" +
            "id=" + getId() +
            ", publicId='" + getPublicId() + "'" +
            ", title='" + getTitle() + "'" +
            ", estimatedHours=" + getEstimatedHours() +
            ", status='" + getStatus() + "'" +
            ", totalLoggedHours=" + getTotalLoggedHours() +
            "}";
    }
}
