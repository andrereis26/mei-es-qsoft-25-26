package com.example.projectmanagement.service.impl;

import com.example.projectmanagement.config.JwtProperties;
import com.example.projectmanagement.dto.request.LoginRequest;
import com.example.projectmanagement.dto.response.AuthResponse;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.security.JwtService;
import com.example.projectmanagement.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;
        private final JwtProperties jwtProperties;
        private final UserRepository userRepository;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                                                   JwtService jwtService,
                                                   JwtProperties jwtProperties,
                           UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
                this.jwtProperties = jwtProperties;
        this.userRepository = userRepository;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails principal = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);

        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found after authentication"));

        return new AuthResponse(token, jwtProperties.getExpiration(), user.getRole().name());
    }
}
