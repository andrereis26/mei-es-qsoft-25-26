package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.ProjectRequest;
import com.example.projectmanagement.dto.response.ProjectResponse;

import java.util.List;

public interface ProjectService {

    ProjectResponse create(ProjectRequest request);

    ProjectResponse update(String publicId, ProjectRequest request);

    void delete(String publicId);

    ProjectResponse getById(String publicId);

    List<ProjectResponse> getAll();
}
