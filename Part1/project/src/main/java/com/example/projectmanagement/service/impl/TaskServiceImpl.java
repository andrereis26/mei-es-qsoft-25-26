package com.example.projectmanagement.service.impl;

import com.example.projectmanagement.dto.request.TaskRequest;
import com.example.projectmanagement.dto.response.TaskResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.exception.ResourceNotFoundException;
import com.example.projectmanagement.mapper.TaskMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Task;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.TaskStatus;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.TaskRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.repository.WorkLogRepository;
import com.example.projectmanagement.security.AuthenticatedUserService;
import com.example.projectmanagement.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final WorkLogRepository workLogRepository;
    private final TaskMapper taskMapper;
    private final AuthenticatedUserService authenticatedUserService;

    public TaskServiceImpl(TaskRepository taskRepository,
                           ProjectRepository projectRepository,
                           UserRepository userRepository,
                           WorkLogRepository workLogRepository,
                           TaskMapper taskMapper,
                           AuthenticatedUserService authenticatedUserService) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.workLogRepository = workLogRepository;
        this.taskMapper = taskMapper;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Override
    public TaskResponse create(TaskRequest request) {
        Project project = getProjectByName(request.getProjectName());
        User employee = getEmployeeByUsername(request.getAssignedEmployeeUsername());
        if (taskRepository.existsByTitleAndProject(request.getTitle(), project)) {
            throw new BusinessException("Task title already exists for this project");
        }
        if (request.getStatus() == TaskStatus.COMPLETED) {
            throw new BusinessException("Task cannot start as COMPLETED");
        }
        Task task = new Task(
                null,
                UUID.randomUUID().toString(),
                request.getTitle(),
                request.getEstimatedHours(),
                request.getStatus(),
                BigDecimal.ZERO,
                project,
                employee
        );
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public TaskResponse update(String publicId, TaskRequest request) {
        Task task = getTask(publicId);
        Project project = getProjectByName(request.getProjectName());
        User employee = getEmployeeByUsername(request.getAssignedEmployeeUsername());
        enforceTaskUpdatePermissions(task, request);
        if (!task.getTitle().equals(request.getTitle()) && taskRepository.existsByTitleAndProject(request.getTitle(), project)) {
            throw new BusinessException("Task title already exists for this project");
        }
        task.setTitle(request.getTitle());
        task.setEstimatedHours(request.getEstimatedHours());
        task.setProject(project);
        task.setAssignedEmployee(employee);
        validateTaskStatusChange(task, request.getStatus());
        task.setStatus(request.getStatus());
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public void delete(String publicId) {
        Task task = getTask(publicId);
        taskRepository.delete(task);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getById(String publicId) {
        return taskMapper.toResponse(getTask(publicId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getAll() {
        return taskRepository.findAll().stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getByProject(String projectId) {
        Project project = getProjectByIdentifier(projectId);
        return taskRepository.findAllByProject(project).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public void updateLoggedHours(Task task, BigDecimal totalLoggedHours) {
        task.setTotalLoggedHours(totalLoggedHours);
        taskRepository.save(task);
    }

    private Task getTask(String publicId) {
        return taskRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private Project getProjectByIdentifier(String identifier) {
        return projectRepository.findByPublicId(identifier)
                .orElseGet(() -> projectRepository.findByName(identifier)
                        .orElseThrow(() -> new ResourceNotFoundException("Project not found")));
    }

    private Project getProjectByName(String name) {
        return projectRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private User getEmployeeByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        if (user.getRole() == UserRole.ADMIN) {
            return user;
        }
        if (user.getRole() == UserRole.EMPLOYEE || user.getRole() == UserRole.MANAGER) {
            return user;
        }
        throw new BusinessException("Invalid user role for task assignment");
    }

    private void validateTaskStatusChange(Task task, TaskStatus newStatus) {
        if (newStatus == TaskStatus.COMPLETED) {
            BigDecimal totalLogged = workLogRepository.sumHoursByTask(task);
            if (totalLogged.compareTo(task.getEstimatedHours()) < 0) {
                throw new BusinessException("Task cannot be marked as COMPLETED before logging estimated hours");
            }
        }
    }

    private void enforceTaskUpdatePermissions(Task task, TaskRequest request) {
        UserRole role = authenticatedUserService.getCurrentRole().orElse(null);
        if (role != UserRole.EMPLOYEE) {
            return;
        }
        String username = authenticatedUserService.getCurrentUsername()
                .orElseThrow(() -> new BusinessException("Unable to determine current user"));
        if (!task.getAssignedEmployee().getUsername().equals(username)) {
            throw new BusinessException("Employees can only update tasks assigned to them");
        }
        if (!task.getProject().getName().equals(request.getProjectName())) {
            throw new BusinessException("Employees cannot change the project for a task");
        }
        if (!task.getAssignedEmployee().getUsername().equals(request.getAssignedEmployeeUsername())) {
            throw new BusinessException("Employees cannot reassign tasks");
        }
        if (request.getEstimatedHours().compareTo(task.getEstimatedHours()) != 0) {
            throw new BusinessException("Employees cannot change estimated hours");
        }
        if (!task.getTitle().equals(request.getTitle())) {
            throw new BusinessException("Employees cannot rename tasks");
        }
    }
}
