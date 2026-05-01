package com.example.projectmanagement.service;

import com.example.projectmanagement.domain.*; // for static metamodels
import com.example.projectmanagement.domain.Project;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.service.criteria.ProjectCriteria;
import com.example.projectmanagement.service.dto.ProjectDTO;
import com.example.projectmanagement.service.mapper.ProjectMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Project} entities in the database.
 * The main input is a {@link ProjectCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ProjectDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ProjectQueryService extends QueryService<Project> {

    private static final Logger LOG = LoggerFactory.getLogger(ProjectQueryService.class);

    private final ProjectRepository projectRepository;

    private final ProjectMapper projectMapper;

    public ProjectQueryService(ProjectRepository projectRepository, ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
    }

    /**
     * Return a {@link Page} of {@link ProjectDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ProjectDTO> findByCriteria(ProjectCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Project> specification = createSpecification(criteria);
        return projectRepository.findAll(specification, page).map(projectMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ProjectCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Project> specification = createSpecification(criteria);
        return projectRepository.count(specification);
    }

    /**
     * Function to convert {@link ProjectCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Project> createSpecification(ProjectCriteria criteria) {
        Specification<Project> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Project_.id),
                buildStringSpecification(criteria.getPublicId(), Project_.publicId),
                buildStringSpecification(criteria.getName(), Project_.name),
                buildRangeSpecification(criteria.getDeadline(), Project_.deadline),
                buildRangeSpecification(criteria.getBudget(), Project_.budget),
                buildRangeSpecification(criteria.getHourlyRate(), Project_.hourlyRate),
                buildRangeSpecification(criteria.getTotalEstimatedHours(), Project_.totalEstimatedHours),
                buildRangeSpecification(criteria.getTotalWorkedHours(), Project_.totalWorkedHours),
                buildSpecification(criteria.getTasksId(), root -> root.join(Project_.tasks, JoinType.LEFT).get(Task_.id)),
                buildSpecification(criteria.getManagerId(), root -> root.join(Project_.manager, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getReportId(), root -> root.join(Project_.report, JoinType.LEFT).get(Report_.id))
            );
        }
        return specification;
    }
}
