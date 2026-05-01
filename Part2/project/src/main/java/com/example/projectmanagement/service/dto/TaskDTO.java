package com.example.projectmanagement.service.dto;

import com.example.projectmanagement.domain.enumeration.TaskStatus;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.example.projectmanagement.domain.Task} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TaskDTO implements Serializable {

    private Long id;

    @NotNull
    private String publicId;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[A-Za-z0-9_-]+$")
    private String title;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal estimatedHours;

    @NotNull
    private TaskStatus status;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal totalLoggedHours;

    @NotNull
    private UserDTO assignedEmployee;

    @NotNull
    private ProjectDTO project;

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

    public UserDTO getAssignedEmployee() {
        return assignedEmployee;
    }

    public void setAssignedEmployee(UserDTO assignedEmployee) {
        this.assignedEmployee = assignedEmployee;
    }

    public ProjectDTO getProject() {
        return project;
    }

    public void setProject(ProjectDTO project) {
        this.project = project;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TaskDTO)) {
            return false;
        }

        TaskDTO taskDTO = (TaskDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, taskDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TaskDTO{" +
            "id=" + getId() +
            ", publicId='" + getPublicId() + "'" +
            ", title='" + getTitle() + "'" +
            ", estimatedHours=" + getEstimatedHours() +
            ", status='" + getStatus() + "'" +
            ", totalLoggedHours=" + getTotalLoggedHours() +
            ", assignedEmployee=" + getAssignedEmployee() +
            ", project=" + getProject() +
            "}";
    }
}
