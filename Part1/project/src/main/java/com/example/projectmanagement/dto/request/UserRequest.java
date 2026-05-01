package com.example.projectmanagement.dto.request;

import com.example.projectmanagement.model.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload used to create or update a user")
public class UserRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Username must be alphanumeric")
    @Size(min = 3, max = 50)
    @Schema(description = "Alphanumeric username (3-50 characters)", example = "projectManager01")
    private String username;

    @NotBlank
    @Size(min = 8, message = "Password must have at least 8 characters")
    @Schema(description = "Password with a minimum length of 8 characters", example = "StrongPass123!")
    private String password;

    @NotNull
    @Schema(description = "Role assigned to the user", example = "MANAGER")
    private UserRole role;

    public UserRequest() {
    }

    public UserRequest(String username, String password, UserRole role) {
        this.username = username;
        this.password = password;
        this.role = role;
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

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
