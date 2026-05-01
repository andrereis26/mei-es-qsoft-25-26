package com.example.projectmanagement.WrokLogTests;

import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.repository.TaskRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.repository.WorkLogRepository;
import com.example.projectmanagement.service.WorkLogService;
import com.example.projectmanagement.dto.request.WorkLogRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import com.example.projectmanagement.model.Task;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.enums.TaskStatus;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.ProjectRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for WorkLogServiceImpl using the Detroit (Classical) testing approach.
 * This class loads the full Spring context and uses real beans and database interactions
 * to test the integration between components. It's basically an integration test (service, repository, db).
 */
@SpringBootTest
@Transactional
class WorkLogDetroitTest {
    private static final BigDecimal COMMON_ESTIMATED_HOURS = BigDecimal.valueOf(10);
    private static final BigDecimal COMMON_TOTAL_LOGGED_HOURS = BigDecimal.ZERO;
    private static final BigDecimal HOURS_WORKED_FOR_WORK_LOG_REQUEST = BigDecimal.valueOf(5);
    private static final BigDecimal PROJECT_BUDGET = BigDecimal.valueOf(500000);
    private static final BigDecimal PROJECT_HOURLY_RATE = BigDecimal.valueOf(85);
    private static final BigDecimal PROJECT_TOTAL_ESTIMATED_HOURS = BigDecimal.valueOf(600);
    private static final BigDecimal PROJECT_TOTAL_WORKED_HOURS = BigDecimal.ZERO;
    private static final LocalDate PROJECT_DEAD_LINE = LocalDate.now().plusDays(60);

    @Autowired
    private WorkLogRepository workLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private WorkLogService workLogService;

    private User employee;
    private User manager;
    private Task task;
    private Project project;
    private User otherEmployee;

    @BeforeEach
    void setUp() {
        final String managerPublicId = "manager-public-id";
        final String managerUsername = "manager";
        final String managerPassword = "Pa$$w0rd!";
        final UserRole managerRole = UserRole.MANAGER;
        manager = new User(null, managerPublicId, managerUsername, managerPassword, managerRole);
        manager = userRepository.save(manager);

        final String projectPublicId = "project-public-id";
        final String projectName = "Test Project Common";
        project = new Project(null, projectPublicId, projectName, PROJECT_DEAD_LINE, PROJECT_BUDGET, PROJECT_HOURLY_RATE,
                PROJECT_TOTAL_ESTIMATED_HOURS, PROJECT_TOTAL_WORKED_HOURS, manager);
        project = projectRepository.save(project);

        final String userPublicId = "user-public-id";
        final String username = "testuser";
        final String password = "Pa$$w0rd!";
        final UserRole userRole = UserRole.EMPLOYEE;
        employee = new User(null, userPublicId, username, password, userRole);
        employee = userRepository.save(employee);

        final String taskPublicId = "task-public-id";
        final String taskTitle = "Test Task";
        final TaskStatus taskStatus = TaskStatus.PENDING;
        task = new Task(null, taskPublicId, taskTitle, COMMON_ESTIMATED_HOURS, taskStatus, COMMON_TOTAL_LOGGED_HOURS,
                project, employee);
        task = taskRepository.save(task);

        otherEmployee = new User(null, "u-88", "someoneElse", "hash", UserRole.EMPLOYEE);
        otherEmployee = userRepository.save(otherEmployee);
    }

    @Test
    void employeeCannotLogHoursForAnotherUser_Detroit() {
        // simulate authentication as otherEmployee
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(otherEmployee.getUsername(), otherEmployee.getPassword(), new ArrayList<>())
        );

        WorkLogRequest request = new WorkLogRequest(
                task.getTitle(),
                project.getName(),
                employee.getUsername(),
                LocalDate.now(),
                HOURS_WORKED_FOR_WORK_LOG_REQUEST
        );

        // assert BusinessException is thrown and no WorkLog is created
        assertThrows(BusinessException.class, () -> workLogService.create(request));
        assertEquals(0, workLogRepository.findAllByTask(task).size()); // no work logs created for the task (on boot db is not empty)
    }

    @Test
    void assignmentMismatchTriggersFailure() {
        // simulate authentication as manager
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(manager.getUsername(), manager.getPassword(), new ArrayList<>())
        );

        WorkLogRequest request = new WorkLogRequest(
                task.getTitle(),
                project.getName(),
                otherEmployee.getUsername(),
                LocalDate.now().minusDays(1),
                HOURS_WORKED_FOR_WORK_LOG_REQUEST
        );

        // assert BusinessException is thrown and no WorkLog is created
        assertThrows(BusinessException.class, () -> workLogService.create(request));
        assertEquals(0, workLogRepository.findAllByTask(task).size()); // no work logs created for the task (on boot db is not empty)
    }
}
