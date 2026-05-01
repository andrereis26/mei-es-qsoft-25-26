package com.example.projectmanagement.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ControllerFlowIT {

    @Autowired
    private TestRestTemplate restTemplate;

    private HttpHeaders adminHeaders;
    private HttpHeaders managerHeaders;
    private HttpHeaders employeeHeaders;

    @BeforeEach
    void initTokens() {
        adminHeaders = authenticatedHeaders("adminUser", "AdminPass123");
        managerHeaders = authenticatedHeaders("manager1", "ManagerPass123");
        employeeHeaders = authenticatedHeaders("employee1", "EmployeePass123");
    }

    @Test
    void authEndpointIssuesTokens() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> body = new LinkedHashMap<>();
        body.put("username", "manager1");
        body.put("password", "ManagerPass123");

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/login",
                new HttpEntity<>(body, headers),
                Map.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().get("accessToken").toString().length() > 20);
    }

    @Test
    void userControllerCreatesAndRetrievesAccounts() {
        Map<String, Object> createPayload = new LinkedHashMap<>();
        createPayload.put("username", "flowUser" + randomToken());
        createPayload.put("password", "FlowPassword1!");
        createPayload.put("role", "EMPLOYEE");

        ResponseEntity<Map> createResponse = restTemplate.postForEntity(
                "/api/users",
                new HttpEntity<>(createPayload, adminHeaders),
                Map.class
        );

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        String publicId = createResponse.getBody().get("id").toString();

        ResponseEntity<Map> getResponse = restTemplate.exchange(
                "/api/users/" + publicId,
                HttpMethod.GET,
                new HttpEntity<>(adminHeaders),
                Map.class
        );

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals(publicId, getResponse.getBody().get("id"));
    }

    @Test
    void projectControllerManagesProjects() {
        Map<String, Object> createPayload = new LinkedHashMap<>();
        String projectName = "proj" + randomToken();
        createPayload.put("name", projectName);
        createPayload.put("deadline", LocalDate.now().plusDays(55).toString());
        createPayload.put("budget", 78000);
        createPayload.put("hourlyRate", 85);
        createPayload.put("totalEstimatedHours", 420);
        createPayload.put("managerUsername", "manager1");

        ResponseEntity<Map> createResponse = restTemplate.postForEntity(
                "/api/projects",
                new HttpEntity<>(createPayload, managerHeaders),
                Map.class
        );

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        String projectId = createResponse.getBody().get("id").toString();
        assertEquals(projectName, createResponse.getBody().get("name"));

        ResponseEntity<Map> getResponse = restTemplate.exchange(
                "/api/projects/" + projectId,
                HttpMethod.GET,
                new HttpEntity<>(managerHeaders),
                Map.class
        );

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals(projectName, getResponse.getBody().get("name"));
    }

    @Test
    void taskControllerHandlesAssignments() {
        String projectName = "proj" + randomToken();
        Map<String, Object> projectPayload = new LinkedHashMap<>();
        projectPayload.put("name", projectName);
        projectPayload.put("deadline", LocalDate.now().plusDays(40).toString());
        projectPayload.put("budget", 56000);
        projectPayload.put("hourlyRate", 72);
        projectPayload.put("totalEstimatedHours", 310);
        projectPayload.put("managerUsername", "manager1");
        restTemplate.postForEntity(
                "/api/projects",
                new HttpEntity<>(projectPayload, managerHeaders),
                Map.class
        );

        String taskTitle = "task" + randomToken();
        Map<String, Object> taskPayload = new LinkedHashMap<>();
        taskPayload.put("title", taskTitle);
        taskPayload.put("estimatedHours", BigDecimal.valueOf(60));
        taskPayload.put("status", "PENDING");
        taskPayload.put("projectName", projectName);
        taskPayload.put("assignedEmployeeUsername", "employee1");

        ResponseEntity<Map> createResponse = restTemplate.postForEntity(
                "/api/tasks",
                new HttpEntity<>(taskPayload, managerHeaders),
                Map.class
        );

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        String taskId = createResponse.getBody().get("id").toString();

        taskPayload.put("status", "IN_PROGRESS");
        ResponseEntity<Map> updateResponse = restTemplate.exchange(
                "/api/tasks/" + taskId,
                HttpMethod.PUT,
                new HttpEntity<>(taskPayload, employeeHeaders),
                Map.class
        );

        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertEquals("IN_PROGRESS", updateResponse.getBody().get("status"));
    }

    @Test
    void workLogControllerTracksHours() {
        String projectName = "proj" + randomToken();
        String taskTitle = "task" + randomToken();

        Map<String, Object> projectPayload = new LinkedHashMap<>();
        projectPayload.put("name", projectName);
        projectPayload.put("deadline", LocalDate.now().plusDays(50).toString());
        projectPayload.put("budget", 64000);
        projectPayload.put("hourlyRate", 78);
        projectPayload.put("totalEstimatedHours", 330);
        projectPayload.put("managerUsername", "manager1");
        restTemplate.postForEntity(
                "/api/projects",
                new HttpEntity<>(projectPayload, managerHeaders),
                Map.class
        );

        Map<String, Object> taskPayload = new LinkedHashMap<>();
        taskPayload.put("title", taskTitle);
        taskPayload.put("estimatedHours", BigDecimal.valueOf(45));
        taskPayload.put("status", "PENDING");
        taskPayload.put("projectName", projectName);
        taskPayload.put("assignedEmployeeUsername", "employee1");
        restTemplate.postForEntity(
                "/api/tasks",
                new HttpEntity<>(taskPayload, managerHeaders),
                Map.class
        );

        Map<String, Object> workLogPayload = new LinkedHashMap<>();
        workLogPayload.put("taskTitle", taskTitle);
        workLogPayload.put("projectName", projectName);
        workLogPayload.put("employeeUsername", "employee1");
        workLogPayload.put("date", LocalDate.now().toString());
        workLogPayload.put("hoursWorked", 3);

        ResponseEntity<Map> createResponse = restTemplate.postForEntity(
                "/api/work-logs",
                new HttpEntity<>(workLogPayload, employeeHeaders),
                Map.class
        );

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        String workLogId = createResponse.getBody().get("id").toString();

        ResponseEntity<Map> getResponse = restTemplate.exchange(
                "/api/work-logs/" + workLogId,
                HttpMethod.GET,
                new HttpEntity<>(managerHeaders),
                Map.class
        );

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals(3, ((Number) getResponse.getBody().get("hoursWorked")).intValue());
    }

    @Test
    void reportControllerUpdatesComments() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("projectName", "AlphaProject");
        payload.put("comment", "Integration update " + randomToken());

        ResponseEntity<Map> response = restTemplate.exchange(
                "/api/reports/AlphaProject",
                HttpMethod.PUT,
                new HttpEntity<>(payload, managerHeaders),
                Map.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(((Map<?, ?>) response.getBody().get("project")).containsKey("name"));
    }

    private HttpHeaders authenticatedHeaders(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> login = new LinkedHashMap<>();
        login.put("username", username);
        login.put("password", password);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/auth/login",
                new HttpEntity<>(login, headers),
                Map.class
        );

        HttpHeaders result = new HttpHeaders();
        result.setContentType(MediaType.APPLICATION_JSON);
        result.setBearerAuth(response.getBody().get("accessToken").toString());
        return result;
    }

    private String randomToken() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
