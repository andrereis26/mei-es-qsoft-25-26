package com.example.projectmanagement.mapper;

import com.example.projectmanagement.dto.response.ReportCommentResponse;
import com.example.projectmanagement.dto.response.ReportResponse;
import com.example.projectmanagement.model.Report;
import com.example.projectmanagement.model.ReportComment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReportMapper {

    private final ProjectMapper projectMapper;

    public ReportMapper(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    public ReportResponse toResponse(Report report) {
        if (report == null) {
            return null;
        }
        List<ReportCommentResponse> comments = report.getComments().stream()
                .map(this::toCommentResponse)
                .toList();
        return new ReportResponse(
                report.getPublicId(),
                projectMapper.toResponse(report.getProject(), report),
                report.getTotalEstimatedHours(),
                report.getTotalWorkedHours(),
                report.getRemainingBudget(),
                report.isOverBudget(),
                comments
        );
    }

    private ReportCommentResponse toCommentResponse(ReportComment comment) {
        return new ReportCommentResponse(comment.getTimestamp(), comment.getText());
    }
}
