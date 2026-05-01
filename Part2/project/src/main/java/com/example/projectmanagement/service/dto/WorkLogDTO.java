package com.example.projectmanagement.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.example.projectmanagement.domain.WorkLog} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class WorkLogDTO implements Serializable {

    private Long id;

    @NotNull
    private String publicId;

    @NotNull
    private LocalDate date;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal hoursWorked;

    @NotNull
    private UserDTO employee;

    @NotNull
    private TaskDTO task;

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

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(BigDecimal hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public UserDTO getEmployee() {
        return employee;
    }

    public void setEmployee(UserDTO employee) {
        this.employee = employee;
    }

    public TaskDTO getTask() {
        return task;
    }

    public void setTask(TaskDTO task) {
        this.task = task;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkLogDTO)) {
            return false;
        }

        WorkLogDTO workLogDTO = (WorkLogDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, workLogDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WorkLogDTO{" +
            "id=" + getId() +
            ", publicId='" + getPublicId() + "'" +
            ", date='" + getDate() + "'" +
            ", hoursWorked=" + getHoursWorked() +
            ", employee=" + getEmployee() +
            ", task=" + getTask() +
            "}";
    }
}
