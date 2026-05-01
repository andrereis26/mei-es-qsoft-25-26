package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.TaskRequest;
import com.example.projectmanagement.exception.BusinessException;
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
import com.example.projectmanagement.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkLogRepository workLogRepository;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    private TaskServiceImpl taskService;

    private Project storedProject;
    private User assignedEmployee;
    private Task storedTask;

    @BeforeEach
    void setUp() {
        taskService = new TaskServiceImpl(taskRepository, projectRepository, userRepository, workLogRepository, taskMapper, authenticatedUserService);
        assignedEmployee = new User(12L, "emp-12", "employeeAlpha", "pass", UserRole.EMPLOYEE);
        storedProject = new Project(4L, "proj-4", "AlphaPlan", LocalDate.now().plusDays(25), new BigDecimal("8000"), new BigDecimal("50"), new BigDecimal("200"), new BigDecimal("120"), assignedEmployee);
        storedTask = new Task(7L, "task-7", "Original", new BigDecimal("40"), TaskStatus.IN_PROGRESS, new BigDecimal("10"), storedProject, assignedEmployee);
    }

    @Test
    void employeeCannotChangeProjectDuringUpdate() {
        TaskRequest request = new TaskRequest(
                storedTask.getTitle(),
                storedTask.getEstimatedHours(),
                storedTask.getStatus(),
                "OtherProject",
                assignedEmployee.getUsername()
        );
        Project otherProject = new Project(5L, "proj-5", "OtherProject", LocalDate.now().plusDays(90), new BigDecimal("6000"), new BigDecimal("45"), new BigDecimal("180"), new BigDecimal("0"), assignedEmployee);

        given(taskRepository.findByPublicId("task-7")).willReturn(Optional.of(storedTask));
        given(projectRepository.findByName("OtherProject")).willReturn(Optional.of(otherProject));
        given(userRepository.findByUsername(assignedEmployee.getUsername())).willReturn(Optional.of(assignedEmployee));
        given(authenticatedUserService.getCurrentRole()).willReturn(Optional.of(UserRole.EMPLOYEE));
        given(authenticatedUserService.getCurrentUsername()).willReturn(Optional.of(assignedEmployee.getUsername()));

        assertThrows(BusinessException.class, () -> taskService.update("task-7", request));
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void completionRequiresLoggedHours() {
        TaskRequest request = new TaskRequest(
                storedTask.getTitle(),
                storedTask.getEstimatedHours(),
                TaskStatus.COMPLETED,
                storedProject.getName(),
                assignedEmployee.getUsername()
        );

    given(taskRepository.findByPublicId("task-7")).willReturn(Optional.of(storedTask));
    given(projectRepository.findByName(storedProject.getName())).willReturn(Optional.of(storedProject));
    given(userRepository.findByUsername(assignedEmployee.getUsername())).willReturn(Optional.of(assignedEmployee));
        given(authenticatedUserService.getCurrentRole()).willReturn(Optional.of(UserRole.MANAGER));
        given(workLogRepository.sumHoursByTask(storedTask)).willReturn(new BigDecimal("5"));

        assertThrows(BusinessException.class, () -> taskService.update("task-7", request));
        verify(taskRepository, never()).save(any(Task.class));
    }
}
