package com.example.projectmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credentials required to authenticate")
public class LoginRequest {

    @NotBlank
    @Schema(description = "Unique username for the account", example = "adminUser")
    private String username;

    @NotBlank
    @Schema(description = "Plain-text password that will be verified", example = "AdminPass123")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
