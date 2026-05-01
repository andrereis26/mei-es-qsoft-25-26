package com.example.projectmanagement.security;

import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    public AuthenticatedUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        Object principal = authentication.getPrincipal();
        String username;
        if (principal instanceof org.springframework.security.core.userdetails.User userDetails) {
            username = userDetails.getUsername();
        } else if (principal instanceof String strPrincipal) {
            if ("anonymousUser".equals(strPrincipal)) {
                return Optional.empty();
            }
            username = strPrincipal;
        } else {
            return Optional.empty();
        }
        return userRepository.findByUsername(username);
    }

    public Optional<String> getCurrentUsername() {
        return getCurrentUser().map(User::getUsername);
    }

    public Optional<UserRole> getCurrentRole() {
        return getCurrentUser().map(User::getRole);
    }

    public boolean hasRole(UserRole role) {
        return getCurrentRole().map(role::equals).orElse(false);
    }
}
