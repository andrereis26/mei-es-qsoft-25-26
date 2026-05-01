package com.example.projectmanagement.service.impl;

import com.example.projectmanagement.domain.Report;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.service.ReportService;
import com.example.projectmanagement.service.dto.ReportDTO;
import com.example.projectmanagement.service.mapper.ReportMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.example.projectmanagement.domain.Report}.
 */
@Service
@Transactional
public class ReportServiceImpl implements ReportService {

    private static final Logger LOG = LoggerFactory.getLogger(ReportServiceImpl.class);

    private final ReportRepository reportRepository;

    private final ReportMapper reportMapper;

    public ReportServiceImpl(ReportRepository reportRepository, ReportMapper reportMapper) {
        this.reportRepository = reportRepository;
        this.reportMapper = reportMapper;
    }

    @Override
    public ReportDTO save(ReportDTO reportDTO) {
        LOG.debug("Request to save Report : {}", reportDTO);
        Report report = reportMapper.toEntity(reportDTO);
        report = reportRepository.save(report);
        return reportMapper.toDto(report);
    }

    @Override
    public ReportDTO update(ReportDTO reportDTO) {
        LOG.debug("Request to update Report : {}", reportDTO);
        Report report = reportMapper.toEntity(reportDTO);
        report = reportRepository.save(report);
        return reportMapper.toDto(report);
    }

    @Override
    public Optional<ReportDTO> partialUpdate(ReportDTO reportDTO) {
        LOG.debug("Request to partially update Report : {}", reportDTO);

        return reportRepository
            .findById(reportDTO.getId())
            .map(existingReport -> {
                reportMapper.partialUpdate(existingReport, reportDTO);

                return existingReport;
            })
            .map(reportRepository::save)
            .map(reportMapper::toDto);
    }

    public Page<ReportDTO> findAllWithEagerRelationships(Pageable pageable) {
        return reportRepository.findAllWithEagerRelationships(pageable).map(reportMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReportDTO> findOne(Long id) {
        LOG.debug("Request to get Report : {}", id);
        return reportRepository.findOneWithEagerRelationships(id).map(reportMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Report : {}", id);
        reportRepository.deleteById(id);
    }
}
