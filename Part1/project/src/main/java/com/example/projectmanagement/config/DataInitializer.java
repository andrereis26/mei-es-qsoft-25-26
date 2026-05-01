package com.example.projectmanagement.config;

import com.example.projectmanagement.dto.request.ProjectRequest;
import com.example.projectmanagement.dto.request.TaskRequest;
import com.example.projectmanagement.dto.request.UserRequest;
import com.example.projectmanagement.dto.request.WorkLogRequest;
import com.example.projectmanagement.dto.response.ProjectResponse;
import com.example.projectmanagement.dto.response.TaskResponse;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.model.enums.TaskStatus;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.service.ProjectService;
import com.example.projectmanagement.service.TaskService;
import com.example.projectmanagement.service.UserService;
import com.example.projectmanagement.service.WorkLogService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final ProjectService projectService;
    private final TaskService taskService;
    private final WorkLogService workLogService;

    public DataInitializer(UserService userService,
                           ProjectService projectService,
                           TaskService taskService,
                           WorkLogService workLogService) {
        this.userService = userService;
        this.projectService = projectService;
        this.taskService = taskService;
        this.workLogService = workLogService;
    }

    @Override
    public void run(String... args) {
        if (!userService.getAll().isEmpty()) {
            return;
        }

        UserResponse admin = userService.create(new UserRequest("adminUser", "AdminPass123", UserRole.ADMIN));
        UserResponse manager = userService.create(new UserRequest("manager1", "ManagerPass123", UserRole.MANAGER));
        UserResponse employee1 = userService.create(new UserRequest("employee1", "EmployeePass123", UserRole.EMPLOYEE));
        UserResponse employee2 = userService.create(new UserRequest("employee2", "EmployeePass123", UserRole.EMPLOYEE));

        ProjectResponse projectAlpha = projectService.create(new ProjectRequest(
                "AlphaProject",
                LocalDate.now().plusMonths(2),
                new BigDecimal("50000"),
                new BigDecimal("75"),
                new BigDecimal("400"),
                manager.getUsername()
        ));

        ProjectResponse projectBeta = projectService.create(new ProjectRequest(
                "BetaProject",
                LocalDate.now().plusMonths(3),
                new BigDecimal("80000"),
                new BigDecimal("80"),
                new BigDecimal("600"),
                manager.getUsername()
        ));

        TaskResponse alphaTask1 = taskService.create(new TaskRequest(
                "DesignPhase",
                new BigDecimal("120"),
                TaskStatus.IN_PROGRESS,
                projectAlpha.getName(),
                employee1.getUsername()
        ));

        TaskResponse alphaTask2 = taskService.create(new TaskRequest(
                "Implementation",
                new BigDecimal("200"),
                TaskStatus.PENDING,
                projectAlpha.getName(),
                employee2.getUsername()
        ));

        TaskResponse betaTask1 = taskService.create(new TaskRequest(
                "Planning",
                new BigDecimal("150"),
                TaskStatus.IN_PROGRESS,
                projectBeta.getName(),
                employee1.getUsername()
        ));

        List.of(
                new WorkLogRequest(alphaTask1.getTitle(), projectAlpha.getName(), employee1.getUsername(), LocalDate.now().minusDays(3), new BigDecimal("30")),
                new WorkLogRequest(alphaTask1.getTitle(), projectAlpha.getName(), employee1.getUsername(), LocalDate.now().minusDays(1), new BigDecimal("20")),
                new WorkLogRequest(alphaTask2.getTitle(), projectAlpha.getName(), employee2.getUsername(), LocalDate.now().minusDays(2), new BigDecimal("10")),
                new WorkLogRequest(betaTask1.getTitle(), projectBeta.getName(), employee1.getUsername(), LocalDate.now().minusDays(4), new BigDecimal("40"))
        ).forEach(workLogService::create);

        projectService.getById(projectAlpha.getId());
        projectService.getById(projectBeta.getId());
    }
}
