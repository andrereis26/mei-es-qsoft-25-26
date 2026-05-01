package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.TaskRequest;
import com.example.projectmanagement.dto.response.TaskResponse;

import java.util.List;

public interface TaskService {

    TaskResponse create(TaskRequest request);

    TaskResponse update(String publicId, TaskRequest request);

    void delete(String publicId);

    TaskResponse getById(String publicId);

    List<TaskResponse> getAll();

    List<TaskResponse> getByProject(String projectId);
}
