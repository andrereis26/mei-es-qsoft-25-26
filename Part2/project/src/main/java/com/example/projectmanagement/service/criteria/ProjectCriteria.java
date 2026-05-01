package com.example.projectmanagement.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.example.projectmanagement.domain.Project} entity. This class is used
 * in {@link com.example.projectmanagement.web.rest.ProjectResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /projects?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProjectCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter publicId;

    private StringFilter name;

    private LocalDateFilter deadline;

    private BigDecimalFilter budget;

    private BigDecimalFilter hourlyRate;

    private BigDecimalFilter totalEstimatedHours;

    private BigDecimalFilter totalWorkedHours;

    private LongFilter tasksId;

    private LongFilter managerId;

    private LongFilter reportId;

    private Boolean distinct;

    public ProjectCriteria() {}

    public ProjectCriteria(ProjectCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.publicId = other.optionalPublicId().map(StringFilter::copy).orElse(null);
        this.name = other.optionalName().map(StringFilter::copy).orElse(null);
        this.deadline = other.optionalDeadline().map(LocalDateFilter::copy).orElse(null);
        this.budget = other.optionalBudget().map(BigDecimalFilter::copy).orElse(null);
        this.hourlyRate = other.optionalHourlyRate().map(BigDecimalFilter::copy).orElse(null);
        this.totalEstimatedHours = other.optionalTotalEstimatedHours().map(BigDecimalFilter::copy).orElse(null);
        this.totalWorkedHours = other.optionalTotalWorkedHours().map(BigDecimalFilter::copy).orElse(null);
        this.tasksId = other.optionalTasksId().map(LongFilter::copy).orElse(null);
        this.managerId = other.optionalManagerId().map(LongFilter::copy).orElse(null);
        this.reportId = other.optionalReportId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ProjectCriteria copy() {
        return new ProjectCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getPublicId() {
        return publicId;
    }

    public Optional<StringFilter> optionalPublicId() {
        return Optional.ofNullable(publicId);
    }

    public StringFilter publicId() {
        if (publicId == null) {
            setPublicId(new StringFilter());
        }
        return publicId;
    }

    public void setPublicId(StringFilter publicId) {
        this.publicId = publicId;
    }

    public StringFilter getName() {
        return name;
    }

    public Optional<StringFilter> optionalName() {
        return Optional.ofNullable(name);
    }

    public StringFilter name() {
        if (name == null) {
            setName(new StringFilter());
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public LocalDateFilter getDeadline() {
        return deadline;
    }

    public Optional<LocalDateFilter> optionalDeadline() {
        return Optional.ofNullable(deadline);
    }

    public LocalDateFilter deadline() {
        if (deadline == null) {
            setDeadline(new LocalDateFilter());
        }
        return deadline;
    }

    public void setDeadline(LocalDateFilter deadline) {
        this.deadline = deadline;
    }

    public BigDecimalFilter getBudget() {
        return budget;
    }

    public Optional<BigDecimalFilter> optionalBudget() {
        return Optional.ofNullable(budget);
    }

    public BigDecimalFilter budget() {
        if (budget == null) {
            setBudget(new BigDecimalFilter());
        }
        return budget;
    }

    public void setBudget(BigDecimalFilter budget) {
        this.budget = budget;
    }

    public BigDecimalFilter getHourlyRate() {
        return hourlyRate;
    }

    public Optional<BigDecimalFilter> optionalHourlyRate() {
        return Optional.ofNullable(hourlyRate);
    }

    public BigDecimalFilter hourlyRate() {
        if (hourlyRate == null) {
            setHourlyRate(new BigDecimalFilter());
        }
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimalFilter hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimalFilter getTotalEstimatedHours() {
        return totalEstimatedHours;
    }

    public Optional<BigDecimalFilter> optionalTotalEstimatedHours() {
        return Optional.ofNullable(totalEstimatedHours);
    }

    public BigDecimalFilter totalEstimatedHours() {
        if (totalEstimatedHours == null) {
            setTotalEstimatedHours(new BigDecimalFilter());
        }
        return totalEstimatedHours;
    }

    public void setTotalEstimatedHours(BigDecimalFilter totalEstimatedHours) {
        this.totalEstimatedHours = totalEstimatedHours;
    }

    public BigDecimalFilter getTotalWorkedHours() {
        return totalWorkedHours;
    }

    public Optional<BigDecimalFilter> optionalTotalWorkedHours() {
        return Optional.ofNullable(totalWorkedHours);
    }

    public BigDecimalFilter totalWorkedHours() {
        if (totalWorkedHours == null) {
            setTotalWorkedHours(new BigDecimalFilter());
        }
        return totalWorkedHours;
    }

    public void setTotalWorkedHours(BigDecimalFilter totalWorkedHours) {
        this.totalWorkedHours = totalWorkedHours;
    }

    public LongFilter getTasksId() {
        return tasksId;
    }

    public Optional<LongFilter> optionalTasksId() {
        return Optional.ofNullable(tasksId);
    }

    public LongFilter tasksId() {
        if (tasksId == null) {
            setTasksId(new LongFilter());
        }
        return tasksId;
    }

    public void setTasksId(LongFilter tasksId) {
        this.tasksId = tasksId;
    }

    public LongFilter getManagerId() {
        return managerId;
    }

    public Optional<LongFilter> optionalManagerId() {
        return Optional.ofNullable(managerId);
    }

    public LongFilter managerId() {
        if (managerId == null) {
            setManagerId(new LongFilter());
        }
        return managerId;
    }

    public void setManagerId(LongFilter managerId) {
        this.managerId = managerId;
    }

    public LongFilter getReportId() {
        return reportId;
    }

    public Optional<LongFilter> optionalReportId() {
        return Optional.ofNullable(reportId);
    }

    public LongFilter reportId() {
        if (reportId == null) {
            setReportId(new LongFilter());
        }
        return reportId;
    }

    public void setReportId(LongFilter reportId) {
        this.reportId = reportId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final ProjectCriteria that = (ProjectCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(publicId, that.publicId) &&
            Objects.equals(name, that.name) &&
            Objects.equals(deadline, that.deadline) &&
            Objects.equals(budget, that.budget) &&
            Objects.equals(hourlyRate, that.hourlyRate) &&
            Objects.equals(totalEstimatedHours, that.totalEstimatedHours) &&
            Objects.equals(totalWorkedHours, that.totalWorkedHours) &&
            Objects.equals(tasksId, that.tasksId) &&
            Objects.equals(managerId, that.managerId) &&
            Objects.equals(reportId, that.reportId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            publicId,
            name,
            deadline,
            budget,
            hourlyRate,
            totalEstimatedHours,
            totalWorkedHours,
            tasksId,
            managerId,
            reportId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProjectCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalPublicId().map(f -> "publicId=" + f + ", ").orElse("") +
            optionalName().map(f -> "name=" + f + ", ").orElse("") +
            optionalDeadline().map(f -> "deadline=" + f + ", ").orElse("") +
            optionalBudget().map(f -> "budget=" + f + ", ").orElse("") +
            optionalHourlyRate().map(f -> "hourlyRate=" + f + ", ").orElse("") +
            optionalTotalEstimatedHours().map(f -> "totalEstimatedHours=" + f + ", ").orElse("") +
            optionalTotalWorkedHours().map(f -> "totalWorkedHours=" + f + ", ").orElse("") +
            optionalTasksId().map(f -> "tasksId=" + f + ", ").orElse("") +
            optionalManagerId().map(f -> "managerId=" + f + ", ").orElse("") +
            optionalReportId().map(f -> "reportId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
