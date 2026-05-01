package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.ReportRequest;
import com.example.projectmanagement.dto.response.ReportResponse;

import java.util.List;

public interface ReportService {

    ReportResponse create(ReportRequest request);

    ReportResponse updateByProject(String projectIdentifier, ReportRequest request);

    void delete(String publicId);

    ReportResponse getById(String publicId);

    List<ReportResponse> getAll();

    ReportResponse getByProject(String projectId);
}
