package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.WorkLogRequest;
import com.example.projectmanagement.dto.response.WorkLogResponse;

import java.util.List;

public interface WorkLogService {

    WorkLogResponse create(WorkLogRequest request);

    WorkLogResponse update(String publicId, WorkLogRequest request);

    void delete(String publicId);

    WorkLogResponse getById(String publicId);

    List<WorkLogResponse> getAll();

    List<WorkLogResponse> getByTask(String taskIdentifier, String projectName);
}
