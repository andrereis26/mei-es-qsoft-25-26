package com.example.projectmanagement.ReportTests;

import com.example.projectmanagement.dto.request.ReportRequest;
import com.example.projectmanagement.dto.response.ReportResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.impl.ReportServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
public class ReportServiceImplTestDetroit {

    @Autowired
    private ReportServiceImpl reportService;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        reportRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createDuplicateReport_ThrowsException_Detroit() {
        // Arrange
        User manager = new User(null, UUID.randomUUID().toString(), "testManager2", "password", UserRole.MANAGER);
        manager = userRepository.save(manager);

        Project project = new Project(null, "proj-2", "DuplicateTestProject", LocalDate.now().plusDays(60),
                                    new BigDecimal("15000"), new BigDecimal("75"), new BigDecimal("200"), new BigDecimal("0"), manager);
        project = projectRepository.save(project);

        ReportRequest request = new ReportRequest("DuplicateTestProject");
        request.setComment("First report");
        reportService.create(request); // Create first report

        ReportRequest duplicateRequest = new ReportRequest("DuplicateTestProject");
        duplicateRequest.setComment("Duplicate report");

        // Act & Assert
        assertThrows(BusinessException.class, () -> reportService.create(duplicateRequest));
    }

    @Test
    void createValidReport_ReturnsReportResponse_Detroit() {
        // Arrange
        User manager = new User(null, UUID.randomUUID().toString(), "testManager", "password", UserRole.MANAGER);
        manager = userRepository.save(manager);

        Project project = new Project(null, "proj-1", "ValidTestProject", LocalDate.now().plusDays(30),
                                    new BigDecimal("10000"), new BigDecimal("50"), new BigDecimal("200"), new BigDecimal("50"), manager);
        project = projectRepository.save(project);

        ReportRequest request = new ReportRequest("ValidTestProject");
        request.setComment("Initial report");

        // Act
        ReportResponse response = reportService.create(request);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("ValidTestProject", response.getProject().getName());
        assertTrue(response.getComments().size() > 0);
    }
}