package com.example.projectmanagement.service;

import com.example.projectmanagement.domain.*; // for static metamodels
import com.example.projectmanagement.domain.Report;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.service.criteria.ReportCriteria;
import com.example.projectmanagement.service.dto.ReportDTO;
import com.example.projectmanagement.service.mapper.ReportMapper;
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
 * Service for executing complex queries for {@link Report} entities in the database.
 * The main input is a {@link ReportCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ReportDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ReportQueryService extends QueryService<Report> {

    private static final Logger LOG = LoggerFactory.getLogger(ReportQueryService.class);

    private final ReportRepository reportRepository;

    private final ReportMapper reportMapper;

    public ReportQueryService(ReportRepository reportRepository, ReportMapper reportMapper) {
        this.reportRepository = reportRepository;
        this.reportMapper = reportMapper;
    }

    /**
     * Return a {@link Page} of {@link ReportDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ReportDTO> findByCriteria(ReportCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Report> specification = createSpecification(criteria);
        return reportRepository.findAll(specification, page).map(reportMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ReportCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Report> specification = createSpecification(criteria);
        return reportRepository.count(specification);
    }

    /**
     * Function to convert {@link ReportCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Report> createSpecification(ReportCriteria criteria) {
        Specification<Report> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Report_.id),
                buildStringSpecification(criteria.getPublicId(), Report_.publicId),
                buildRangeSpecification(criteria.getTotalEstimatedHours(), Report_.totalEstimatedHours),
                buildRangeSpecification(criteria.getTotalWorkedHours(), Report_.totalWorkedHours),
                buildRangeSpecification(criteria.getRemainingBudget(), Report_.remainingBudget),
                buildSpecification(criteria.getOverBudget(), Report_.overBudget),
                buildSpecification(criteria.getProjectId(), root -> root.join(Report_.project, JoinType.LEFT).get(Project_.id)),
                buildSpecification(criteria.getCommentsId(), root -> root.join(Report_.comments, JoinType.LEFT).get(ReportComment_.id))
            );
        }
        return specification;
    }
}
