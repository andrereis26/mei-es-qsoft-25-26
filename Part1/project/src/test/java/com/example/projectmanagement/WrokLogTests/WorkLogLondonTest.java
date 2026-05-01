package com.example.projectmanagement.WrokLogTests;

import com.example.projectmanagement.controller.WorkLogController;
import com.example.projectmanagement.dto.request.WorkLogRequest;
import com.example.projectmanagement.dto.response.TaskResponse;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.dto.response.WorkLogResponse;
import com.example.projectmanagement.model.WorkLog;
import com.example.projectmanagement.service.WorkLogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/**
 * Test class for WorkLog entity using the London (Mockist) testing approach.
 */
@ExtendWith(MockitoExtension.class)
class WorkLogLondonTest {

    @Mock
    private WorkLogService workLogService;

    @InjectMocks
    private WorkLogController workLogController;

    private static final BigDecimal HOURS_WORKED_FOR_WORK_LOG_REQUEST = BigDecimal.valueOf(3);
    @Test
    void workLogControllerTracksHours_London() {
        WorkLogRequest request = new WorkLogRequest("task123", "proj123",
                "employee1", LocalDate.now(), HOURS_WORKED_FOR_WORK_LOG_REQUEST);

        WorkLogResponse workLogResponse = new WorkLogResponse(
                "id123",
                mock(TaskResponse.class),
                mock(UserResponse.class),
                LocalDate.now(),
                HOURS_WORKED_FOR_WORK_LOG_REQUEST
        );

        when(workLogService.create(any(WorkLogRequest.class)))
                .thenReturn(workLogResponse);

        ResponseEntity<WorkLogResponse> response = workLogController.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HOURS_WORKED_FOR_WORK_LOG_REQUEST, response.getBody().getHoursWorked());
        verify(workLogService).create(argThat(req ->
                req.getHoursWorked().equals(HOURS_WORKED_FOR_WORK_LOG_REQUEST)
        ));
    }
}
