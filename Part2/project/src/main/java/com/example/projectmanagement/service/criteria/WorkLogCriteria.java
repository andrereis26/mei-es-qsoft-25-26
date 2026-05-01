package com.example.projectmanagement.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.example.projectmanagement.domain.WorkLog} entity. This class is used
 * in {@link com.example.projectmanagement.web.rest.WorkLogResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /work-logs?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class WorkLogCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter publicId;

    private LocalDateFilter date;

    private BigDecimalFilter hoursWorked;

    private LongFilter employeeId;

    private LongFilter taskId;

    private Boolean distinct;

    public WorkLogCriteria() {}

    public WorkLogCriteria(WorkLogCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.publicId = other.optionalPublicId().map(StringFilter::copy).orElse(null);
        this.date = other.optionalDate().map(LocalDateFilter::copy).orElse(null);
        this.hoursWorked = other.optionalHoursWorked().map(BigDecimalFilter::copy).orElse(null);
        this.employeeId = other.optionalEmployeeId().map(LongFilter::copy).orElse(null);
        this.taskId = other.optionalTaskId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public WorkLogCriteria copy() {
        return new WorkLogCriteria(this);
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

    public LocalDateFilter getDate() {
        return date;
    }

    public Optional<LocalDateFilter> optionalDate() {
        return Optional.ofNullable(date);
    }

    public LocalDateFilter date() {
        if (date == null) {
            setDate(new LocalDateFilter());
        }
        return date;
    }

    public void setDate(LocalDateFilter date) {
        this.date = date;
    }

    public BigDecimalFilter getHoursWorked() {
        return hoursWorked;
    }

    public Optional<BigDecimalFilter> optionalHoursWorked() {
        return Optional.ofNullable(hoursWorked);
    }

    public BigDecimalFilter hoursWorked() {
        if (hoursWorked == null) {
            setHoursWorked(new BigDecimalFilter());
        }
        return hoursWorked;
    }

    public void setHoursWorked(BigDecimalFilter hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public LongFilter getEmployeeId() {
        return employeeId;
    }

    public Optional<LongFilter> optionalEmployeeId() {
        return Optional.ofNullable(employeeId);
    }

    public LongFilter employeeId() {
        if (employeeId == null) {
            setEmployeeId(new LongFilter());
        }
        return employeeId;
    }

    public void setEmployeeId(LongFilter employeeId) {
        this.employeeId = employeeId;
    }

    public LongFilter getTaskId() {
        return taskId;
    }

    public Optional<LongFilter> optionalTaskId() {
        return Optional.ofNullable(taskId);
    }

    public LongFilter taskId() {
        if (taskId == null) {
            setTaskId(new LongFilter());
        }
        return taskId;
    }

    public void setTaskId(LongFilter taskId) {
        this.taskId = taskId;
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
        final WorkLogCriteria that = (WorkLogCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(publicId, that.publicId) &&
            Objects.equals(date, that.date) &&
            Objects.equals(hoursWorked, that.hoursWorked) &&
            Objects.equals(employeeId, that.employeeId) &&
            Objects.equals(taskId, that.taskId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, publicId, date, hoursWorked, employeeId, taskId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WorkLogCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalPublicId().map(f -> "publicId=" + f + ", ").orElse("") +
            optionalDate().map(f -> "date=" + f + ", ").orElse("") +
            optionalHoursWorked().map(f -> "hoursWorked=" + f + ", ").orElse("") +
            optionalEmployeeId().map(f -> "employeeId=" + f + ", ").orElse("") +
            optionalTaskId().map(f -> "taskId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
