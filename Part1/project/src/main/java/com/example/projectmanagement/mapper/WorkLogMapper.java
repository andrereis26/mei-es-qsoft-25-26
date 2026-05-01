package com.example.projectmanagement.mapper;

import com.example.projectmanagement.dto.response.TaskResponse;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.dto.response.WorkLogResponse;
import com.example.projectmanagement.model.WorkLog;
import org.springframework.stereotype.Component;

@Component
public class WorkLogMapper {

    private final TaskMapper taskMapper;
    private final UserMapper userMapper;

    public WorkLogMapper(TaskMapper taskMapper, UserMapper userMapper) {
        this.taskMapper = taskMapper;
        this.userMapper = userMapper;
    }

    public WorkLogResponse toResponse(WorkLog workLog) {
        if (workLog == null) {
            return null;
        }
        TaskResponse taskResponse = taskMapper.toResponse(workLog.getTask());
        UserResponse employeeResponse = userMapper.toResponse(workLog.getEmployee());
        return new WorkLogResponse(
                workLog.getPublicId(),
                taskResponse,
                employeeResponse,
                workLog.getDate(),
                workLog.getHoursWorked()
        );
    }
}
