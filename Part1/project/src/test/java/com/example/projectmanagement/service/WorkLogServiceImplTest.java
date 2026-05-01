package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.WorkLogRequest;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.mapper.WorkLogMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Task;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.TaskStatus;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.model.WorkLog;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.repository.TaskRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.repository.WorkLogRepository;
import com.example.projectmanagement.security.AuthenticatedUserService;
import com.example.projectmanagement.service.impl.WorkLogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WorkLogServiceImplTest {

    @Mock
    private WorkLogRepository workLogRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private WorkLogMapper workLogMapper;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    private WorkLogServiceImpl workLogService;

    private Project project;
    private Task task;
    private User taskAssignee;

    @BeforeEach
    void setUp() {
        workLogService = new WorkLogServiceImpl(workLogRepository, taskRepository, userRepository, projectRepository, reportRepository, workLogMapper, authenticatedUserService);
        taskAssignee = new User(21L, "u-21", "assigned", "hash", UserRole.EMPLOYEE);
        project = new Project(11L, "pr-11", "SigmaProject", LocalDate.now().plusDays(45), new BigDecimal("9000"), new BigDecimal("55"), new BigDecimal("300"), new BigDecimal("120"), taskAssignee);
        task = new Task(33L, "t-33", "Assemble", new BigDecimal("60"), TaskStatus.IN_PROGRESS, new BigDecimal("12"), project, taskAssignee);
    }

    @Test
    void employeeCannotLogHoursForAnotherUser() {
        WorkLogRequest request = new WorkLogRequest(
                task.getTitle(),
                project.getName(),
                taskAssignee.getUsername(),
                LocalDate.now(),
                new BigDecimal("3")
        );

        given(projectRepository.findByPublicId(project.getName())).willReturn(Optional.empty());
        given(projectRepository.findByName(project.getName())).willReturn(Optional.of(project));
        given(taskRepository.findByTitleAndProject(task.getTitle(), project)).willReturn(Optional.of(task));
        given(userRepository.findByUsername(taskAssignee.getUsername())).willReturn(Optional.of(taskAssignee));
        given(authenticatedUserService.getCurrentRole()).willReturn(Optional.of(UserRole.EMPLOYEE));
        given(authenticatedUserService.getCurrentUsername()).willReturn(Optional.of("outsider"));

        assertThrows(BusinessException.class, () -> workLogService.create(request));
        verify(workLogRepository, never()).save(any(WorkLog.class));
    }

    @Test
    void assignmentMismatchTriggersFailure() {
        User otherEmployee = new User(22L, "u-22", "someoneElse", "hash", UserRole.EMPLOYEE);
        WorkLogRequest request = new WorkLogRequest(
                task.getTitle(),
                project.getName(),
                otherEmployee.getUsername(),
                LocalDate.now().minusDays(1),
                new BigDecimal("5")
        );

        given(projectRepository.findByPublicId(project.getName())).willReturn(Optional.empty());
        given(projectRepository.findByName(project.getName())).willReturn(Optional.of(project));
        given(taskRepository.findByTitleAndProject(task.getTitle(), project)).willReturn(Optional.of(task));
        given(userRepository.findByUsername(otherEmployee.getUsername())).willReturn(Optional.of(otherEmployee));
        given(authenticatedUserService.getCurrentRole()).willReturn(Optional.of(UserRole.MANAGER));

        assertThrows(BusinessException.class, () -> workLogService.create(request));
        verify(workLogRepository, never()).save(any(WorkLog.class));
    }
}
