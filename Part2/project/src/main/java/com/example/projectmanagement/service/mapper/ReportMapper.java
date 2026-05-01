package com.example.projectmanagement.service.mapper;

import com.example.projectmanagement.domain.Project;
import com.example.projectmanagement.domain.Report;
import com.example.projectmanagement.service.dto.ProjectDTO;
import com.example.projectmanagement.service.dto.ReportDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Report} and its DTO {@link ReportDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReportMapper extends EntityMapper<ReportDTO, Report> {
    @Mapping(target = "project", source = "project", qualifiedByName = "projectName")
    ReportDTO toDto(Report s);

    @Named("projectName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProjectDTO toDtoProjectName(Project project);
}
