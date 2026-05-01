package com.example.projectmanagement.dto.response;

import com.example.projectmanagement.model.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User representation returned by the API")
public class UserResponse {

    @Schema(description = "Public identifier of the user", example = "USR-3f5e8c9a")
    private String id;

    @Schema(description = "Unique username", example = "manager1")
    private String username;

    @Schema(description = "Assigned role", example = "MANAGER")
    private UserRole role;

    public UserResponse() {
    }

    public UserResponse(String id, String username, UserRole role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
