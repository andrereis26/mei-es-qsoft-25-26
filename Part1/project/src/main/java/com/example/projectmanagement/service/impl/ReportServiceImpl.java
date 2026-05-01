package com.example.projectmanagement.service.impl;

import com.example.projectmanagement.dto.request.ReportRequest;
import com.example.projectmanagement.dto.response.ReportResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.exception.ResourceNotFoundException;
import com.example.projectmanagement.mapper.ReportMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import com.example.projectmanagement.model.ReportComment;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final ProjectRepository projectRepository;
    private final ReportMapper reportMapper;

    public ReportServiceImpl(ReportRepository reportRepository,
                             ProjectRepository projectRepository,
                             ReportMapper reportMapper) {
        this.reportRepository = reportRepository;
        this.projectRepository = projectRepository;
        this.reportMapper = reportMapper;
    }

    @Override
    public ReportResponse create(ReportRequest request) {
        Project project = getProjectByIdentifier(request.getProjectName());
        reportRepository.findByProject(project).ifPresent(report -> {
            throw new BusinessException("Report already exists for this project");
        });
        Report report = buildReport(project, null);
        appendCommentIfPresent(report, request.getComment());
        return reportMapper.toResponse(reportRepository.save(report));
    }

    @Override
    public ReportResponse updateByProject(String projectIdentifier, ReportRequest request) {
        Report report = getReportByProjectIdentifier(projectIdentifier);

        Project targetProject = getProjectByIdentifier(request.getProjectName());
        reportRepository.findByProject(targetProject)
                .filter(existing -> !existing.getId().equals(report.getId()))
                .ifPresent(existing -> {
                    throw new BusinessException("Another report already exists for this project");
                });

        report.setProject(targetProject);
        updateReportMetrics(report, targetProject);
        appendCommentIfPresent(report, request.getComment());
        return reportMapper.toResponse(reportRepository.save(report));
    }

    @Override
    public void delete(String publicId) {
        Report report = getReport(publicId);
        reportRepository.delete(report);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getById(String publicId) {
        return reportMapper.toResponse(getReport(publicId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportResponse> getAll() {
        return reportRepository.findAll().stream()
                .map(reportMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getByProject(String projectId) {
        Project project = getProjectByIdentifier(projectId);
        Report report = reportRepository.findByProject(project)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found for project"));
        return reportMapper.toResponse(report);
    }

    private Project getProjectByIdentifier(String identifier) {
        return projectRepository.findByPublicId(identifier)
                .orElseGet(() -> projectRepository.findByName(identifier)
                        .orElseThrow(() -> new ResourceNotFoundException("Project not found")));
    }

    private Report getReport(String publicId) {
        return reportRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));
    }

    private Report getReportByProjectIdentifier(String identifier) {
        return reportRepository.findByProject_PublicId(identifier)
                .or(() -> reportRepository.findByProject_Name(identifier))
                .orElseThrow(() -> new ResourceNotFoundException("Report not found for project"));
    }

    private Report buildReport(Project project, Report existing) {
        Report report = existing;
        if (report == null) {
            report = new Report(null, UUID.randomUUID().toString(), project,
                    project.getTotalEstimatedHours(), project.getTotalWorkedHours(), BigDecimal.ZERO, false, new ArrayList<>());
        }
        updateReportMetrics(report, project);
        return report;
    }

    private void updateReportMetrics(Report report, Project project) {
        BigDecimal remainingBudget = project.getBudget()
                .subtract(project.getHourlyRate().multiply(project.getTotalWorkedHours()));
        boolean overBudget = remainingBudget.signum() < 0;
        report.setTotalEstimatedHours(project.getTotalEstimatedHours());
        report.setTotalWorkedHours(project.getTotalWorkedHours());
        report.setRemainingBudget(remainingBudget);
        report.setOverBudget(overBudget);
    }

    private void appendCommentIfPresent(Report report, String commentText) {
        if (commentText == null) {
            return;
        }
        String trimmed = commentText.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        report.addComment(new ReportComment(LocalDateTime.now(), trimmed));
    }
}
