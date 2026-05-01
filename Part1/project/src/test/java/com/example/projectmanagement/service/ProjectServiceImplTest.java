package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.ProjectRequest;
import com.example.projectmanagement.dto.response.ProjectResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.mapper.ProjectMapper;
import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.impl.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private ProjectRequest referenceRequest;

    @BeforeEach
    void setUp() {
        referenceRequest = new ProjectRequest(
                "Omega42",
                LocalDate.now().plusDays(5),
                new BigDecimal("1500"),
                new BigDecimal("60"),
                new BigDecimal("200"),
                "leadManager"
        );
    }

    @Test
    void createRejectsPastDeadline() {
        ProjectRequest request = new ProjectRequest(
                referenceRequest.getName(),
                LocalDate.now().minusDays(2),
                referenceRequest.getBudget(),
                referenceRequest.getHourlyRate(),
                referenceRequest.getTotalEstimatedHours(),
                referenceRequest.getManagerUsername()
        );

        assertThrows(BusinessException.class, () -> projectService.create(request));
        verify(projectRepository, never()).save(any());
    }

    @Test
    void createRejectsEmployeeAsManager() {
        when(projectRepository.existsByName(referenceRequest.getName())).thenReturn(false);
        User employee = new User(
                1L,
                UUID.randomUUID().toString(),
                referenceRequest.getManagerUsername(),
                "secret",
                UserRole.EMPLOYEE
        );
        when(userRepository.findByUsername(referenceRequest.getManagerUsername()))
                .thenReturn(Optional.of(employee));

        assertThrows(BusinessException.class, () -> projectService.create(referenceRequest));
        verify(projectRepository, never()).save(any());
    }
}
