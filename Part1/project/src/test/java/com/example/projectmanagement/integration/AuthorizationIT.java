package com.example.projectmanagement.integration;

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

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthorizationIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldDenyAccessWithoutToken() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/projects", String.class);
        assertEquals(401, response.getStatusCode().value());
        assertTrue(response.getStatusCode().isError());
        assertNotNull(response.getHeaders());
    }

    @Test
    void managerCannotCreateUsers() {
        HttpHeaders headers = tokenHeaders("manager1", "ManagerPass123");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", "staff" + randomSuffix());
        body.put("password", "Password123!");
        body.put("role", "EMPLOYEE");

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/users",
                new HttpEntity<>(body, headers),
                String.class
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(response.getStatusCode().value() >= 400);
    }

    @Test
    void employeeCannotCreateProject() {
        HttpHeaders headers = tokenHeaders("employee1", "EmployeePass123");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", "proj" + randomSuffix());
        body.put("deadline", LocalDate.now().plusDays(40).toString());
        body.put("budget", 5000);
        body.put("hourlyRate", 80);
        body.put("totalEstimatedHours", 150);
        body.put("managerUsername", "manager1");

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/projects",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                String.class
        );

    assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void invalidUserPayloadFails() {
        HttpHeaders headers = tokenHeaders("adminUser", "AdminPass123");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", "bad_user");
        body.put("password", "short");
        body.put("role", "EMPLOYEE");

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/users",
                new HttpEntity<>(body, headers),
                String.class
        );

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertNotNull(response.getBody());
    assertTrue(response.getBody().contains("username"));
    }

    private HttpHeaders tokenHeaders(String username, String password) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("username", username);
        payload.put("password", password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<Map> loginResponse = restTemplate.postForEntity(
                "/api/auth/login",
                new HttpEntity<>(payload, headers),
                Map.class
        );

        assertEquals(HttpStatus.OK, loginResponse.getStatusCode());
        Object token = loginResponse.getBody().get("accessToken");

        HttpHeaders result = new HttpHeaders();
        result.setContentType(MediaType.APPLICATION_JSON);
        result.setBearerAuth(token.toString());
        return result;
    }

    private String randomSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
