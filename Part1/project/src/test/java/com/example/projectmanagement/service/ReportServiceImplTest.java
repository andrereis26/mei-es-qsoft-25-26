package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.ReportRequest;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.mapper.ReportMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.service.impl.ReportServiceImpl;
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
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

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
        reportService = new ReportServiceImpl(reportRepository, projectRepository, reportMapper);
        project = new Project(30L, "proj-30", "Gamma", LocalDate.now().plusDays(50), new BigDecimal("12000"), new BigDecimal("55"), new BigDecimal("300"), new BigDecimal("80"), null);
    }

    @Test
    void createRejectsDuplicateReport() {
        Report existing = new Report(90L, "rep-90", project, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, false, null);
        given(projectRepository.findByPublicId("Gamma")).willReturn(Optional.empty());
        given(projectRepository.findByName("Gamma")).willReturn(Optional.of(project));
        given(reportRepository.findByProject(project)).willReturn(Optional.of(existing));

    ReportRequest request = new ReportRequest();
    request.setProjectName("Gamma");
    request.setComment("note");

    assertThrows(BusinessException.class, () -> reportService.create(request));
        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    void updatePreventsSwitchToOccupiedProject() {
        Report current = new Report(52L, "rep-52", project, new BigDecimal("200"), new BigDecimal("140"), new BigDecimal("4000"), false, null);
        Project target = new Project(31L, "proj-31", "Zeta", LocalDate.now().plusDays(60), new BigDecimal("9000"), new BigDecimal("45"), new BigDecimal("280"), new BigDecimal("150"), null);
        Report other = new Report(53L, "rep-53", target, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, true, null);

        given(reportRepository.findByProject_PublicId("Gamma")).willReturn(Optional.of(current));
        given(projectRepository.findByPublicId("Zeta")).willReturn(Optional.empty());
        given(projectRepository.findByName("Zeta")).willReturn(Optional.of(target));
        given(reportRepository.findByProject(target)).willReturn(Optional.of(other));

    ReportRequest request = new ReportRequest();
    request.setProjectName("Zeta");
    request.setComment("s");

    assertThrows(BusinessException.class, () -> reportService.updateByProject("Gamma", request));
        verify(reportRepository, never()).save(current);
    }
}
