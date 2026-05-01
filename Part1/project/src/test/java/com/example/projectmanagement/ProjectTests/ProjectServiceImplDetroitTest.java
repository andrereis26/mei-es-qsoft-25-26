package com.example.projectmanagement.ProjectTests;

import com.example.projectmanagement.dto.request.ProjectRequest;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.impl.ProjectServiceImpl;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ProjectServiceImplDetroitTest {

    @Autowired
    private ProjectServiceImpl projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        reportRepository.deleteAll();
        projectRepository.deleteAll();
    }

    @Test
    void createRejectsPastDeadline() {
        User manager = new User(5L, UUID.randomUUID().toString(), "manager2025", "StrongPass123",
                UserRole.MANAGER);
        userRepository.save(manager);

        ProjectRequest request = new ProjectRequest("ProjectClassic", LocalDate.now().minusDays(2),
                BigDecimal.valueOf(10000), BigDecimal.valueOf(50), BigDecimal.valueOf(100), "manager2025");

        assertThrows(BusinessException.class, () -> projectService.create(request));

        assertTrue(projectRepository.findAll().isEmpty());
    }

    @Test
    void createRejectsEmployeeAsManager() {
        User employee = new User(7L, UUID.randomUUID().toString(), "manager123", "secret", UserRole.EMPLOYEE);
        userRepository.save(employee);

        ProjectRequest request = new ProjectRequest("ProjectInvalidoManager", LocalDate.now().plusDays(5),
                BigDecimal.valueOf(8000), BigDecimal.valueOf(40), BigDecimal.valueOf(120), "manager123");

        assertThrows(BusinessException.class, () -> projectService.create(request));

        assertTrue(projectRepository.findAll().isEmpty());
    }
}
