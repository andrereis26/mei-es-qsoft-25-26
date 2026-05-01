package com.example.projectmanagement.service.mapper;

import com.example.projectmanagement.domain.Task;
import com.example.projectmanagement.domain.User;
import com.example.projectmanagement.domain.WorkLog;
import com.example.projectmanagement.service.dto.TaskDTO;
import com.example.projectmanagement.service.dto.UserDTO;
import com.example.projectmanagement.service.dto.WorkLogDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link WorkLog} and its DTO {@link WorkLogDTO}.
 */
@Mapper(componentModel = "spring")
public interface WorkLogMapper extends EntityMapper<WorkLogDTO, WorkLog> {
    @Mapping(target = "employee", source = "employee", qualifiedByName = "userLogin")
    @Mapping(target = "task", source = "task", qualifiedByName = "taskTitle")
    WorkLogDTO toDto(WorkLog s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("taskTitle")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    TaskDTO toDtoTaskTitle(Task task);
}
