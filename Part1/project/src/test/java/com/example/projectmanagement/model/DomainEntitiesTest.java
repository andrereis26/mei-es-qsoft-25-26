package com.example.projectmanagement.model;

import com.example.projectmanagement.model.enums.TaskStatus;
import com.example.projectmanagement.model.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainEntitiesTest {

    private User manager;
    private Project project;
    private Task task;

    @BeforeEach
    void setUp() {
        manager = new User(101L, "pub-101", "managerFixture", "encoded", UserRole.MANAGER);
        project = new Project(201L, "proj-201", "FixtureProject", LocalDate.now().plusDays(70), new BigDecimal("150000"), new BigDecimal("95"), new BigDecimal("800"), new BigDecimal("120"), manager);
        task = new Task(301L, "task-301", "FixtureTask", new BigDecimal("160"), TaskStatus.IN_PROGRESS, new BigDecimal("40"), project, manager);
        project.getTasks().add(task);
    }

    @Test
    void aggregateProjectAndTaskState() {
        assertEquals("FixtureProject", project.getName());
        assertSame(manager, project.getManager());
        assertEquals(1, project.getTasks().size());
        Task storedTask = project.getTasks().iterator().next();
        storedTask.setStatus(TaskStatus.PENDING);
        storedTask.setTotalLoggedHours(new BigDecimal("40"));
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }

    @Test
    void workLogCarriesTemporalData() {
        WorkLog workLog = new WorkLog(401L, "log-401", task, manager, LocalDate.now().minusDays(2), new BigDecimal("6.5"));
        assertEquals("log-401", workLog.getPublicId());
        workLog.setHoursWorked(new BigDecimal("7.25"));
        workLog.setDate(workLog.getDate().plusDays(1));
        assertEquals(new BigDecimal("7.25"), workLog.getHoursWorked());
    }

    @Test
    void reportCommentSequence() {
        Report report = new Report(501L, "rep-501", project, new BigDecimal("820"), new BigDecimal("410"), new BigDecimal("54000"), false, null);
        ReportComment comment = new ReportComment(LocalDateTime.now(), "Initial note");
        report.addComment(comment);
        assertFalse(report.getComments().isEmpty());
        ReportComment stored = report.getComments().get(0);
        stored.setText(stored.getText() + " updated");
        assertEquals("Initial note updated", report.getComments().get(0).getText());
    }

    @Test
    void userRoleTransition() {
        User employee = new User(601L, "pub-601", "worker", "pwd", UserRole.EMPLOYEE);
        employee.setRole(UserRole.ADMIN);
        assertEquals(UserRole.ADMIN, employee.getRole());
        assertNotNull(List.of(project, task, employee));
    }
}
