package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.UserRequest;
import com.example.projectmanagement.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse create(UserRequest request);

    UserResponse update(String publicId, UserRequest request);

    void delete(String publicId);

    UserResponse getById(String publicId);

    List<UserResponse> getAll();
}
