package com.example.projectmanagement.service.impl;

import com.example.projectmanagement.dto.request.WorkLogRequest;
import com.example.projectmanagement.dto.response.WorkLogResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.exception.ResourceNotFoundException;
import com.example.projectmanagement.mapper.WorkLogMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import com.example.projectmanagement.model.Task;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.WorkLog;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.repository.TaskRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.repository.WorkLogRepository;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.security.AuthenticatedUserService;
import com.example.projectmanagement.service.WorkLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class WorkLogServiceImpl implements WorkLogService {

    private final WorkLogRepository workLogRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ReportRepository reportRepository;
    private final WorkLogMapper workLogMapper;
    private final AuthenticatedUserService authenticatedUserService;

    public WorkLogServiceImpl(WorkLogRepository workLogRepository,
                              TaskRepository taskRepository,
                              UserRepository userRepository,
                              ProjectRepository projectRepository,
                              ReportRepository reportRepository,
                              WorkLogMapper workLogMapper,
                              AuthenticatedUserService authenticatedUserService) {
        this.workLogRepository = workLogRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.reportRepository = reportRepository;
        this.workLogMapper = workLogMapper;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Override
    public WorkLogResponse create(WorkLogRequest request) {
        Project project = getProjectByIdentifier(request.getProjectName());
        Task task = getTaskByTitle(project, request.getTaskTitle());
        User employee = getEmployeeByUsername(request.getEmployeeUsername());
    enforceWorkLogCreationPermissions(task, employee);
        validateTaskAssignment(task, employee);
        WorkLog workLog = new WorkLog(
                null,
                UUID.randomUUID().toString(),
                task,
                employee,
                request.getDate(),
                request.getHoursWorked()
        );
        WorkLog saved = workLogRepository.save(workLog);
        recalculateAggregates(task);
        return workLogMapper.toResponse(saved);
    }

    @Override
    public WorkLogResponse update(String publicId, WorkLogRequest request) {
        WorkLog workLog = getWorkLog(publicId);
    enforceWorkLogMutationPermissions(workLog);
        Task previousTask = workLog.getTask();
        Project project = getProjectByIdentifier(request.getProjectName());
        Task task = getTaskByTitle(project, request.getTaskTitle());
        User employee = getEmployeeByUsername(request.getEmployeeUsername());
    enforceWorkLogCreationPermissions(task, employee);
        validateTaskAssignment(task, employee);
        workLog.setTask(task);
        workLog.setEmployee(employee);
        workLog.setDate(request.getDate());
        workLog.setHoursWorked(request.getHoursWorked());
        WorkLog saved = workLogRepository.save(workLog);
        if (!previousTask.getId().equals(task.getId())) {
            recalculateAggregates(previousTask);
        }
        recalculateAggregates(task);
        return workLogMapper.toResponse(saved);
    }

    @Override
    public void delete(String publicId) {
        WorkLog workLog = getWorkLog(publicId);
        Task task = workLog.getTask();
        workLogRepository.delete(workLog);
        recalculateAggregates(task);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkLogResponse getById(String publicId) {
        return workLogMapper.toResponse(getWorkLog(publicId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkLogResponse> getAll() {
        return workLogRepository.findAll().stream()
                .map(workLogMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkLogResponse> getByTask(String taskIdentifier, String projectName) {
        Task task = getTaskByIdentifier(taskIdentifier, projectName);
        return workLogRepository.findAllByTask(task).stream()
                .map(workLogMapper::toResponse)
                .toList();
    }

    private WorkLog getWorkLog(String publicId) {
        return workLogRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Work log not found"));
    }

    private Project getProjectByIdentifier(String identifier) {
        return projectRepository.findByPublicId(identifier)
                .orElseGet(() -> projectRepository.findByName(identifier)
                        .orElseThrow(() -> new ResourceNotFoundException("Project not found")));
    }

    private Task getTaskByIdentifier(String identifier, String projectName) {
        return taskRepository.findByPublicId(identifier)
                .orElseGet(() -> {
                    if (projectName == null || projectName.isBlank()) {
                        throw new BusinessException("Project name is required when searching by task title");
                    }
                    Project project = getProjectByIdentifier(projectName);
                    return taskRepository.findByTitleAndProject(identifier, project)
                            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
                });
    }

    private Task getTaskByTitle(Project project, String title) {
        return taskRepository.findByTitleAndProject(title, project)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private User getEmployeeByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private void validateTaskAssignment(Task task, User employee) {
        if (!task.getAssignedEmployee().getId().equals(employee.getId())) {
            throw new BusinessException("Work log employee must match task assignee");
        }
    }

    private void recalculateAggregates(Task task) {
        BigDecimal taskHours = workLogRepository.sumHoursByTask(task);
        task.setTotalLoggedHours(taskHours);
        taskRepository.save(task);

        Project project = task.getProject();
        BigDecimal projectHours = workLogRepository.sumHoursByProject(project);
        project.setTotalWorkedHours(projectHours);
        projectRepository.save(project);

        BigDecimal remainingBudget = project.getBudget().subtract(project.getHourlyRate().multiply(projectHours));
        boolean overBudget = remainingBudget.signum() < 0;
    Report report = reportRepository.findByProject(project)
        .orElseGet(() -> new Report(null, UUID.randomUUID().toString(), project,
            project.getTotalEstimatedHours(), projectHours, remainingBudget, overBudget, new ArrayList<>()));
        report.setTotalEstimatedHours(project.getTotalEstimatedHours());
        report.setTotalWorkedHours(projectHours);
        report.setRemainingBudget(remainingBudget);
        report.setOverBudget(overBudget);
        reportRepository.save(report);
    }

    private void enforceWorkLogCreationPermissions(Task task, User employee) {
        UserRole role = authenticatedUserService.getCurrentRole().orElse(null);
        if (role != UserRole.EMPLOYEE) {
            return;
        }
        String username = authenticatedUserService.getCurrentUsername()
                .orElseThrow(() -> new BusinessException("Unable to determine current user"));
        if (!username.equals(employee.getUsername())) {
            throw new BusinessException("Employees can only log hours for themselves");
        }
        if (!task.getAssignedEmployee().getUsername().equals(username)) {
            throw new BusinessException("Employees can only log hours for their assigned tasks");
        }
    }

    private void enforceWorkLogMutationPermissions(WorkLog workLog) {
        UserRole role = authenticatedUserService.getCurrentRole().orElse(null);
        if (role != UserRole.EMPLOYEE) {
            return;
        }
        String username = authenticatedUserService.getCurrentUsername()
                .orElseThrow(() -> new BusinessException("Unable to determine current user"));
        if (!workLog.getEmployee().getUsername().equals(username)) {
            throw new BusinessException("Employees can only modify their own work logs");
        }
    }
}
