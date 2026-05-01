package com.example.projectmanagement.service.mapper;

import com.example.projectmanagement.domain.Project;
import com.example.projectmanagement.domain.User;
import com.example.projectmanagement.service.dto.ProjectDTO;
import com.example.projectmanagement.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Project} and its DTO {@link ProjectDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProjectMapper extends EntityMapper<ProjectDTO, Project> {
    @Mapping(target = "manager", source = "manager", qualifiedByName = "userLogin")
    ProjectDTO toDto(Project s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
