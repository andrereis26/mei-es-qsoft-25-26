package com.example.projectmanagement.mapper;

import com.example.projectmanagement.dto.response.ProjectResponse;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProjectMapper {

    private final UserMapper userMapper;

    public ProjectMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public ProjectResponse toResponse(Project project, Report report) {
        if (project == null) {
            return null;
        }

        BigDecimal totalWorked = project.getTotalWorkedHours();
        BigDecimal remainingBudget;
        boolean overBudget;
        if (report != null) {
            remainingBudget = report.getRemainingBudget();
            overBudget = report.isOverBudget();
        } else {
            BigDecimal hourlyRate = project.getHourlyRate();
            remainingBudget = project.getBudget().subtract(hourlyRate.multiply(totalWorked));
            overBudget = remainingBudget.signum() < 0;
        }

    UserResponse managerResponse = userMapper.toResponse(project.getManager());

    return new ProjectResponse(
                project.getPublicId(),
                project.getName(),
                project.getDeadline(),
                project.getBudget(),
                project.getHourlyRate(),
                project.getTotalEstimatedHours(),
                totalWorked,
        managerResponse,
                remainingBudget,
                overBudget
        );
    }
}
