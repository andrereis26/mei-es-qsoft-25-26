package com.example.projectmanagement.ReportTests;

import com.example.projectmanagement.dto.request.ReportRequest;
import com.example.projectmanagement.dto.response.ReportResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.mapper.ReportMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportServiceImplTestLondon {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ReportMapper reportMapper;

    private ReportServiceImpl reportService;

    private Project project;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        reportService = new ReportServiceImpl(reportRepository, projectRepository, reportMapper);
        project = new Project(1L, "proj-1", "TestProject", LocalDate.now().plusDays(30),
                            new BigDecimal("10000"), new BigDecimal("50"), new BigDecimal("200"), new BigDecimal("50"), null);
    }

    @Test
    void createReport_ThrowsException_WhenDuplicateExists_London() {
        // Arrange
        ReportRequest request = new ReportRequest("TestProject");
        request.setComment("New report");

        Report existingReport = new Report(1L, "rpt-1", project, new BigDecimal("200"), new BigDecimal("0"), new BigDecimal("10000"), false, new ArrayList<>());

        when(projectRepository.findByPublicId("TestProject")).thenReturn(Optional.of(project));
        when(projectRepository.findByName("TestProject")).thenReturn(Optional.of(project));
        when(reportRepository.findByProject(project)).thenReturn(Optional.of(existingReport));

        // Act & Assert
        assertThrows(BusinessException.class, () -> reportService.create(request));
        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    void updateByProject_ThrowsException_WhenDuplicateTargetExists_London() {
        // Arrange
        String projectIdentifier = "proj-1";
        ReportRequest request = new ReportRequest("AnotherProject");
        request.setComment("Update comment");

        Project targetProject = new Project(2L, "proj-2", "AnotherProject", LocalDate.now().plusDays(30),
                            new BigDecimal("20000"), new BigDecimal("100"), new BigDecimal("300"), new BigDecimal("100"), null);
        Report existingReport = new Report(1L, "rpt-1", project, new BigDecimal("200"), new BigDecimal("0"), new BigDecimal("10000"), false, new ArrayList<>());
        Report duplicateReport = new Report(2L, "rpt-2", targetProject, new BigDecimal("300"), new BigDecimal("0"), new BigDecimal("20000"), false, new ArrayList<>());

        when(reportRepository.findByProject_PublicId(projectIdentifier)).thenReturn(Optional.of(existingReport));
        when(projectRepository.findByPublicId("AnotherProject")).thenReturn(Optional.of(targetProject));
        when(projectRepository.findByName("AnotherProject")).thenReturn(Optional.of(targetProject));
        when(reportRepository.findByProject(targetProject)).thenReturn(Optional.of(duplicateReport));

        // Act & Assert
        assertThrows(BusinessException.class, () -> reportService.updateByProject(projectIdentifier, request));
        verify(reportRepository, never()).save(any(Report.class));
    }
}