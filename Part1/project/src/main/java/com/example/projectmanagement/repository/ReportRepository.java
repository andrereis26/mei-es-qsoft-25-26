package com.example.projectmanagement.repository;

import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findByPublicId(String publicId);

    Optional<Report> findByProject(Project project);

    Optional<Report> findByProject_PublicId(String publicId);

    Optional<Report> findByProject_Name(String name);
}
