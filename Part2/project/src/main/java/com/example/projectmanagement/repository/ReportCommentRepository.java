package com.example.projectmanagement.repository;

import com.example.projectmanagement.domain.ReportComment;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ReportComment entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ReportCommentRepository extends JpaRepository<ReportComment, Long> {}
