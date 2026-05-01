package com.example.projectmanagement.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A WorkLog.
 */
@Entity
@Table(name = "work_log")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class WorkLog implements Serializable {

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
    @Column(name = "date", nullable = false)
    private LocalDate date;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "hours_worked", precision = 21, scale = 2, nullable = false)
    private BigDecimal hoursWorked;

    @ManyToOne(optional = false)
    @NotNull
    private User employee;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "workLogs", "assignedEmployee", "project" }, allowSetters = true)
    private Task task;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public WorkLog id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPublicId() {
        return this.publicId;
    }

    public WorkLog publicId(String publicId) {
        this.setPublicId(publicId);
        return this;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public WorkLog date(LocalDate date) {
        this.setDate(date);
        return this;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getHoursWorked() {
        return this.hoursWorked;
    }

    public WorkLog hoursWorked(BigDecimal hoursWorked) {
        this.setHoursWorked(hoursWorked);
        return this;
    }

    public void setHoursWorked(BigDecimal hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public User getEmployee() {
        return this.employee;
    }

    public void setEmployee(User user) {
        this.employee = user;
    }

    public WorkLog employee(User user) {
        this.setEmployee(user);
        return this;
    }

    public Task getTask() {
        return this.task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public WorkLog task(Task task) {
        this.setTask(task);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkLog)) {
            return false;
        }
        return getId() != null && getId().equals(((WorkLog) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WorkLog{" +
            "id=" + getId() +
            ", publicId='" + getPublicId() + "'" +
            ", date='" + getDate() + "'" +
            ", hoursWorked=" + getHoursWorked() +
            "}";
    }
}
