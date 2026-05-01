package com.example.projectmanagement.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Work log entry returned by the API")
public class WorkLogResponse {

    @Schema(description = "Public identifier of the work log", example = "WL-2f7a8e31")
    private String id;

    @Schema(description = "Task associated with the work log")
    private TaskResponse task;

    @Schema(description = "Employee who logged the hours")
    private UserResponse employee;

    @Schema(description = "Date work was performed", example = "2025-10-03")
    private LocalDate date;

    @Schema(description = "Number of hours worked during the session", example = "6.0")
    private BigDecimal hoursWorked;

    public WorkLogResponse() {
    }

    public WorkLogResponse(String id,
                           TaskResponse task,
                           UserResponse employee,
                           LocalDate date,
                           BigDecimal hoursWorked) {
        this.id = id;
        this.task = task;
        this.employee = employee;
        this.date = date;
        this.hoursWorked = hoursWorked;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public TaskResponse getTask() {
        return task;
    }

    public void setTask(TaskResponse task) {
        this.task = task;
    }

    public UserResponse getEmployee() {
        return employee;
    }

    public void setEmployee(UserResponse employee) {
        this.employee = employee;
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
}
