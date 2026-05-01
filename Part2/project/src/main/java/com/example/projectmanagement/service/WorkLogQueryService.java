package com.example.projectmanagement.service;

import com.example.projectmanagement.domain.*; // for static metamodels
import com.example.projectmanagement.domain.WorkLog;
import com.example.projectmanagement.repository.WorkLogRepository;
import com.example.projectmanagement.service.criteria.WorkLogCriteria;
import com.example.projectmanagement.service.dto.WorkLogDTO;
import com.example.projectmanagement.service.mapper.WorkLogMapper;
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
 * Service for executing complex queries for {@link WorkLog} entities in the database.
 * The main input is a {@link WorkLogCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link WorkLogDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class WorkLogQueryService extends QueryService<WorkLog> {

    private static final Logger LOG = LoggerFactory.getLogger(WorkLogQueryService.class);

    private final WorkLogRepository workLogRepository;

    private final WorkLogMapper workLogMapper;

    public WorkLogQueryService(WorkLogRepository workLogRepository, WorkLogMapper workLogMapper) {
        this.workLogRepository = workLogRepository;
        this.workLogMapper = workLogMapper;
    }

    /**
     * Return a {@link Page} of {@link WorkLogDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<WorkLogDTO> findByCriteria(WorkLogCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<WorkLog> specification = createSpecification(criteria);
        return workLogRepository.findAll(specification, page).map(workLogMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(WorkLogCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<WorkLog> specification = createSpecification(criteria);
        return workLogRepository.count(specification);
    }

    /**
     * Function to convert {@link WorkLogCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<WorkLog> createSpecification(WorkLogCriteria criteria) {
        Specification<WorkLog> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), WorkLog_.id),
                buildStringSpecification(criteria.getPublicId(), WorkLog_.publicId),
                buildRangeSpecification(criteria.getDate(), WorkLog_.date),
                buildRangeSpecification(criteria.getHoursWorked(), WorkLog_.hoursWorked),
                buildSpecification(criteria.getEmployeeId(), root -> root.join(WorkLog_.employee, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getTaskId(), root -> root.join(WorkLog_.task, JoinType.LEFT).get(Task_.id))
            );
        }
        return specification;
    }
}
