package com.example.projectmanagement.mapper;

import com.example.projectmanagement.dto.response.ProjectResponse;
import com.example.projectmanagement.dto.response.TaskResponse;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    private final ProjectMapper projectMapper;
    private final UserMapper userMapper;

    public TaskMapper(ProjectMapper projectMapper, UserMapper userMapper) {
        this.projectMapper = projectMapper;
        this.userMapper = userMapper;
    }

    public TaskResponse toResponse(Task task) {
        if (task == null) {
            return null;
        }
        ProjectResponse projectResponse = projectMapper.toResponse(task.getProject(), null);
        UserResponse employeeResponse = userMapper.toResponse(task.getAssignedEmployee());
        return new TaskResponse(
                task.getPublicId(),
                task.getTitle(),
                task.getEstimatedHours(),
                task.getStatus(),
                task.getTotalLoggedHours(),
                projectResponse,
                employeeResponse
        );
    }
}
