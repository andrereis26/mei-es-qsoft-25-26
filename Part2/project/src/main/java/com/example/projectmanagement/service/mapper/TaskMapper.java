package com.example.projectmanagement.service.mapper;

import com.example.projectmanagement.domain.Project;
import com.example.projectmanagement.domain.Task;
import com.example.projectmanagement.domain.User;
import com.example.projectmanagement.service.dto.ProjectDTO;
import com.example.projectmanagement.service.dto.TaskDTO;
import com.example.projectmanagement.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Task} and its DTO {@link TaskDTO}.
 */
@Mapper(componentModel = "spring")
public interface TaskMapper extends EntityMapper<TaskDTO, Task> {
    @Mapping(target = "assignedEmployee", source = "assignedEmployee", qualifiedByName = "userLogin")
    @Mapping(target = "project", source = "project", qualifiedByName = "projectName")
    TaskDTO toDto(Task s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("projectName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProjectDTO toDtoProjectName(Project project);
}
