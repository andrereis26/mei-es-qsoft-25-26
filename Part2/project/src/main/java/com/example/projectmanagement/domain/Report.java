package com.example.projectmanagement.domain;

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
 * A Report.
 */
@Entity
@Table(name = "report")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Report implements Serializable {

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
    @DecimalMin(value = "0")
    @Column(name = "total_estimated_hours", precision = 21, scale = 2, nullable = false)
    private BigDecimal totalEstimatedHours;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "total_worked_hours", precision = 21, scale = 2, nullable = false)
    private BigDecimal totalWorkedHours;

    @NotNull
    @Column(name = "remaining_budget", precision = 21, scale = 2, nullable = false)
    private BigDecimal remainingBudget;

    @NotNull
    @Column(name = "over_budget", nullable = false)
    private Boolean overBudget;

    @JsonIgnoreProperties(value = { "tasks", "manager", "report" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    @JoinColumn(unique = true)
    private Project project;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "report" }, allowSetters = true)
    private Set<ReportComment> comments = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Report id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPublicId() {
        return this.publicId;
    }

    public Report publicId(String publicId) {
        this.setPublicId(publicId);
        return this;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public BigDecimal getTotalEstimatedHours() {
        return this.totalEstimatedHours;
    }

    public Report totalEstimatedHours(BigDecimal totalEstimatedHours) {
        this.setTotalEstimatedHours(totalEstimatedHours);
        return this;
    }

    public void setTotalEstimatedHours(BigDecimal totalEstimatedHours) {
        this.totalEstimatedHours = totalEstimatedHours;
    }

    public BigDecimal getTotalWorkedHours() {
        return this.totalWorkedHours;
    }

    public Report totalWorkedHours(BigDecimal totalWorkedHours) {
        this.setTotalWorkedHours(totalWorkedHours);
        return this;
    }

    public void setTotalWorkedHours(BigDecimal totalWorkedHours) {
        this.totalWorkedHours = totalWorkedHours;
    }

    public BigDecimal getRemainingBudget() {
        return this.remainingBudget;
    }

    public Report remainingBudget(BigDecimal remainingBudget) {
        this.setRemainingBudget(remainingBudget);
        return this;
    }

    public void setRemainingBudget(BigDecimal remainingBudget) {
        this.remainingBudget = remainingBudget;
    }

    public Boolean getOverBudget() {
        return this.overBudget;
    }

    public Report overBudget(Boolean overBudget) {
        this.setOverBudget(overBudget);
        return this;
    }

    public void setOverBudget(Boolean overBudget) {
        this.overBudget = overBudget;
    }

    public Project getProject() {
        return this.project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Report project(Project project) {
        this.setProject(project);
        return this;
    }

    public Set<ReportComment> getComments() {
        return this.comments;
    }

    public void setComments(Set<ReportComment> reportComments) {
        if (this.comments != null) {
            this.comments.forEach(i -> i.setReport(null));
        }
        if (reportComments != null) {
            reportComments.forEach(i -> i.setReport(this));
        }
        this.comments = reportComments;
    }

    public Report comments(Set<ReportComment> reportComments) {
        this.setComments(reportComments);
        return this;
    }

    public Report addComments(ReportComment reportComment) {
        this.comments.add(reportComment);
        reportComment.setReport(this);
        return this;
    }

    public Report removeComments(ReportComment reportComment) {
        this.comments.remove(reportComment);
        reportComment.setReport(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Report)) {
            return false;
        }
        return getId() != null && getId().equals(((Report) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Report{" +
            "id=" + getId() +
            ", publicId='" + getPublicId() + "'" +
            ", totalEstimatedHours=" + getTotalEstimatedHours() +
            ", totalWorkedHours=" + getTotalWorkedHours() +
            ", remainingBudget=" + getRemainingBudget() +
            ", overBudget='" + getOverBudget() + "'" +
            "}";
    }
}
