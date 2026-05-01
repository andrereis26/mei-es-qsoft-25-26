package com.example.projectmanagement.TaskTests;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.projectmanagement.dto.request.TaskRequest;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Task;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.TaskStatus;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.TaskRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.TaskService;

import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
class TaskDetroitTest {

    private static final BigDecimal COMMON_ESTIMATED_HOURS = BigDecimal.valueOf(10);
    private static final BigDecimal COMMON_TOTAL_LOGGED_HOURS = BigDecimal.ZERO;
    private static final BigDecimal PROJECT_BUDGET = BigDecimal.valueOf(500000);
    private static final BigDecimal PROJECT_HOURLY_RATE = BigDecimal.valueOf(85);
    private static final BigDecimal PROJECT_TOTAL_ESTIMATED_HOURS = BigDecimal.valueOf(600);
    private static final BigDecimal PROJECT_TOTAL_WORKED_HOURS = BigDecimal.ZERO;
    private static final LocalDate PROJECT_DEAD_LINE = LocalDate.now().plusDays(60);

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    private User employee;
    private User employee1;
    private User manager;
    private Project project;
    private Project project1;
    private Task task;

    @BeforeEach
    void setUp() {


        // Manager
        final String managerPublicId = "manager-public-id";
        final String managerUsername = "manager";
        final String managerPassword = "Pa$$w0rd!";
        final UserRole managerRole = UserRole.MANAGER;
        manager = new User(null, managerPublicId, managerUsername, managerPassword, managerRole);
        manager = userRepository.save(manager);

        // Empoyee
        final String employeePublicId = "employee-public-id";
        final String employeeUsername = "employeeTest";
        final String employeePassword = "Pa$$w0rd!";
        final UserRole employeeRole = UserRole.EMPLOYEE;
        employee = new User(null, employeePublicId, employeeUsername, employeePassword, employeeRole);
        employee = userRepository.save(employee);

        final String employeePublicId1 = "employee-public-id1";
        final String employeeUsername1 = "employeeTest1";
        final String employeePassword1 = "Pa$$w0rd!1";
        final UserRole employeeRole1 = UserRole.EMPLOYEE;
        employee1 = new User(null, employeePublicId1, employeeUsername1, employeePassword1, employeeRole1);
        employee1 = userRepository.save(employee1);

        // Projects
        final String projectPublicId = "project-public-id";
        final String projectName = "TestProjectCommon";
        project = new Project(null, projectPublicId, projectName, PROJECT_DEAD_LINE, PROJECT_BUDGET,
                PROJECT_HOURLY_RATE,
                PROJECT_TOTAL_ESTIMATED_HOURS, PROJECT_TOTAL_WORKED_HOURS, employee);
        project = projectRepository.save(project);

        final String projectPublicId1 = "project-public-id1";
        final String projectName1 = "TestProjectCommon1";
        project1 = new Project(null, projectPublicId1, projectName1, PROJECT_DEAD_LINE, PROJECT_BUDGET,
                PROJECT_HOURLY_RATE,
                PROJECT_TOTAL_ESTIMATED_HOURS, PROJECT_TOTAL_WORKED_HOURS, employee1);
        project1 = projectRepository.save(project1);

        // Tasks
        final String taskPublicId = "task-public-id";
        final String taskTitle = "Test Task";
        final TaskStatus taskStatus = TaskStatus.PENDING;
        task = new Task(null, taskPublicId, taskTitle, COMMON_ESTIMATED_HOURS, taskStatus, COMMON_TOTAL_LOGGED_HOURS,
                project, employee);
        task = taskRepository.save(task);
    }

    @Test
    void employeeCannotChangeProjectDuringUpdate_Detroit() {
        // Authenticate as employee
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employee.getUsername(), employee.getPassword(), List.of(new SimpleGrantedAuthority("EMPLOYEE"))));

        // Build request attempting to change project
        TaskRequest request = new TaskRequest(
                task.getTitle(),
                task.getEstimatedHours(),
                task.getStatus(),
                project1.getName(), // trying to change project
                employee.getUsername());

        assertThrows(BusinessException.class, () -> taskService.update(task.getPublicId(), request));
    }

    @Test
    void completionRequiresLoggedHours_Detroit() {
        // Authenticate as manager
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(manager.getUsername(), manager.getPassword(), List.of(new SimpleGrantedAuthority("EMPLOYEE"))));

        // Build request to complete task with insufficient logged hours
        TaskRequest request = new TaskRequest(
                task.getTitle(),
                task.getEstimatedHours(),
                TaskStatus.COMPLETED,
                project.getName(),
                employee.getUsername());

        assertThrows(BusinessException.class, () -> taskService.update(task.getPublicId(), request));

        // Confirm that the task status is unchanged
        Task updatedTask = taskRepository.findById(task.getId()).orElseThrow();
        assertEquals(TaskStatus.PENDING, updatedTask.getStatus());
    }
}
