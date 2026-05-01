package com.example.projectmanagement.mapper;

import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        return new UserResponse(
                user.getPublicId(),
                user.getUsername(),
                user.getRole()
        );
    }
}
