package com.example.projectmanagement.service.impl;

import com.example.projectmanagement.dto.request.ProjectRequest;
import com.example.projectmanagement.dto.response.ProjectResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.exception.ResourceNotFoundException;
import com.example.projectmanagement.mapper.ProjectMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              UserRepository userRepository,
                              ReportRepository reportRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.reportRepository = reportRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public ProjectResponse create(ProjectRequest request) {
        validateProjectBusinessRules(request);
        if (projectRepository.existsByName(request.getName())) {
            throw new BusinessException("Project name already exists");
        }
    User manager = getManagerByUsername(request.getManagerUsername());
        Project project = new Project(
                null,
                UUID.randomUUID().toString(),
                request.getName(),
                request.getDeadline(),
                request.getBudget(),
                request.getHourlyRate(),
                request.getTotalEstimatedHours(),
                BigDecimal.ZERO,
                manager
        );
        Project saved = projectRepository.save(project);
        Report report = createOrUpdateReportForProject(saved);
        return projectMapper.toResponse(saved, report);
    }

    @Override
    public ProjectResponse update(String publicId, ProjectRequest request) {
        validateProjectBusinessRules(request);
        Project project = getProjectEntity(publicId);
        if (!project.getName().equals(request.getName()) && projectRepository.existsByName(request.getName())) {
            throw new BusinessException("Project name already exists");
        }
    User manager = getManagerByUsername(request.getManagerUsername());
        project.setName(request.getName());
        project.setDeadline(request.getDeadline());
        project.setBudget(request.getBudget());
        project.setHourlyRate(request.getHourlyRate());
        project.setTotalEstimatedHours(request.getTotalEstimatedHours());
        project.setManager(manager);
        Project saved = projectRepository.save(project);
        Report report = createOrUpdateReportForProject(saved);
        return projectMapper.toResponse(saved, report);
    }

    @Override
    public void delete(String publicId) {
        Project project = getProjectEntity(publicId);
        reportRepository.findByProject(project).ifPresent(reportRepository::delete);
        projectRepository.delete(project);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getById(String publicId) {
        Project project = getProjectEntity(publicId);
        Report report = reportRepository.findByProject(project).orElse(null);
        return projectMapper.toResponse(project, report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAll() {
        return projectRepository.findAll().stream()
                .map(project -> projectMapper.toResponse(project, reportRepository.findByProject(project).orElse(null)))
                .toList();
    }

    public void updateTotals(Project project, BigDecimal totalWorkedHours) {
        project.setTotalWorkedHours(totalWorkedHours);
        projectRepository.save(project);
        createOrUpdateReportForProject(project);
    }

    private void validateProjectBusinessRules(ProjectRequest request) {
        if (request.getDeadline() != null && !request.getDeadline().isAfter(LocalDate.now())) {
            throw new BusinessException("Project deadline must be in the future");
        }
    }

    private User getManagerByUsername(String username) {
        User manager = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
        if (manager.getRole() == UserRole.EMPLOYEE) {
            throw new BusinessException("Assigned manager must have MANAGER or ADMIN role");
        }
        return manager;
    }

    private Project getProjectEntity(String publicId) {
        return projectRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private Report createOrUpdateReportForProject(Project project) {
        BigDecimal remainingBudget = project.getBudget()
                .subtract(project.getHourlyRate().multiply(project.getTotalWorkedHours()));
        boolean overBudget = remainingBudget.signum() < 0;
    Report report = reportRepository.findByProject(project)
        .orElseGet(() -> new Report(null, UUID.randomUUID().toString(), project,
            project.getTotalEstimatedHours(), project.getTotalWorkedHours(), remainingBudget, overBudget, new ArrayList<>()));
        report.setTotalEstimatedHours(project.getTotalEstimatedHours());
        report.setTotalWorkedHours(project.getTotalWorkedHours());
        report.setRemainingBudget(remainingBudget);
        report.setOverBudget(overBudget);
        return reportRepository.save(report);
    }
}
