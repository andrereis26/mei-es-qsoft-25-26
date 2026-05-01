package com.example.projectmanagement.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.example.projectmanagement.domain.Report} entity. This class is used
 * in {@link com.example.projectmanagement.web.rest.ReportResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /reports?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReportCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter publicId;

    private BigDecimalFilter totalEstimatedHours;

    private BigDecimalFilter totalWorkedHours;

    private BigDecimalFilter remainingBudget;

    private BooleanFilter overBudget;

    private LongFilter projectId;

    private LongFilter commentsId;

    private Boolean distinct;

    public ReportCriteria() {}

    public ReportCriteria(ReportCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.publicId = other.optionalPublicId().map(StringFilter::copy).orElse(null);
        this.totalEstimatedHours = other.optionalTotalEstimatedHours().map(BigDecimalFilter::copy).orElse(null);
        this.totalWorkedHours = other.optionalTotalWorkedHours().map(BigDecimalFilter::copy).orElse(null);
        this.remainingBudget = other.optionalRemainingBudget().map(BigDecimalFilter::copy).orElse(null);
        this.overBudget = other.optionalOverBudget().map(BooleanFilter::copy).orElse(null);
        this.projectId = other.optionalProjectId().map(LongFilter::copy).orElse(null);
        this.commentsId = other.optionalCommentsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ReportCriteria copy() {
        return new ReportCriteria(this);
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

    public BigDecimalFilter getRemainingBudget() {
        return remainingBudget;
    }

    public Optional<BigDecimalFilter> optionalRemainingBudget() {
        return Optional.ofNullable(remainingBudget);
    }

    public BigDecimalFilter remainingBudget() {
        if (remainingBudget == null) {
            setRemainingBudget(new BigDecimalFilter());
        }
        return remainingBudget;
    }

    public void setRemainingBudget(BigDecimalFilter remainingBudget) {
        this.remainingBudget = remainingBudget;
    }

    public BooleanFilter getOverBudget() {
        return overBudget;
    }

    public Optional<BooleanFilter> optionalOverBudget() {
        return Optional.ofNullable(overBudget);
    }

    public BooleanFilter overBudget() {
        if (overBudget == null) {
            setOverBudget(new BooleanFilter());
        }
        return overBudget;
    }

    public void setOverBudget(BooleanFilter overBudget) {
        this.overBudget = overBudget;
    }

    public LongFilter getProjectId() {
        return projectId;
    }

    public Optional<LongFilter> optionalProjectId() {
        return Optional.ofNullable(projectId);
    }

    public LongFilter projectId() {
        if (projectId == null) {
            setProjectId(new LongFilter());
        }
        return projectId;
    }

    public void setProjectId(LongFilter projectId) {
        this.projectId = projectId;
    }

    public LongFilter getCommentsId() {
        return commentsId;
    }

    public Optional<LongFilter> optionalCommentsId() {
        return Optional.ofNullable(commentsId);
    }

    public LongFilter commentsId() {
        if (commentsId == null) {
            setCommentsId(new LongFilter());
        }
        return commentsId;
    }

    public void setCommentsId(LongFilter commentsId) {
        this.commentsId = commentsId;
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
        final ReportCriteria that = (ReportCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(publicId, that.publicId) &&
            Objects.equals(totalEstimatedHours, that.totalEstimatedHours) &&
            Objects.equals(totalWorkedHours, that.totalWorkedHours) &&
            Objects.equals(remainingBudget, that.remainingBudget) &&
            Objects.equals(overBudget, that.overBudget) &&
            Objects.equals(projectId, that.projectId) &&
            Objects.equals(commentsId, that.commentsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            publicId,
            totalEstimatedHours,
            totalWorkedHours,
            remainingBudget,
            overBudget,
            projectId,
            commentsId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReportCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalPublicId().map(f -> "publicId=" + f + ", ").orElse("") +
            optionalTotalEstimatedHours().map(f -> "totalEstimatedHours=" + f + ", ").orElse("") +
            optionalTotalWorkedHours().map(f -> "totalWorkedHours=" + f + ", ").orElse("") +
            optionalRemainingBudget().map(f -> "remainingBudget=" + f + ", ").orElse("") +
            optionalOverBudget().map(f -> "overBudget=" + f + ", ").orElse("") +
            optionalProjectId().map(f -> "projectId=" + f + ", ").orElse("") +
            optionalCommentsId().map(f -> "commentsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
