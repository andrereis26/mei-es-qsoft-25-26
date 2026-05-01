package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.LoginRequest;
import com.example.projectmanagement.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request);
}
