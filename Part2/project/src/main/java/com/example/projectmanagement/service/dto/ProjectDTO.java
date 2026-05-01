package com.example.projectmanagement.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.example.projectmanagement.domain.Project} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProjectDTO implements Serializable {

    private Long id;

    @NotNull
    private String publicId;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[A-Za-z0-9_-]+$")
    private String name;

    @NotNull
    private LocalDate deadline;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal budget;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal hourlyRate;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal totalEstimatedHours;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal totalWorkedHours;

    @NotNull
    private UserDTO manager;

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

    public UserDTO getManager() {
        return manager;
    }

    public void setManager(UserDTO manager) {
        this.manager = manager;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProjectDTO)) {
            return false;
        }

        ProjectDTO projectDTO = (ProjectDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, projectDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProjectDTO{" +
            "id=" + getId() +
            ", publicId='" + getPublicId() + "'" +
            ", name='" + getName() + "'" +
            ", deadline='" + getDeadline() + "'" +
            ", budget=" + getBudget() +
            ", hourlyRate=" + getHourlyRate() +
            ", totalEstimatedHours=" + getTotalEstimatedHours() +
            ", totalWorkedHours=" + getTotalWorkedHours() +
            ", manager=" + getManager() +
            "}";
    }
}
