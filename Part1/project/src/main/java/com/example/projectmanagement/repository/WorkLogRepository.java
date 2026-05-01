package com.example.projectmanagement.repository;

import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Task;
import com.example.projectmanagement.model.WorkLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {

    Optional<WorkLog> findByPublicId(String publicId);

    List<WorkLog> findAllByTask(Task task);

    @Query("SELECT COALESCE(SUM(w.hoursWorked), 0) FROM WorkLog w WHERE w.task = :task")
    BigDecimal sumHoursByTask(@Param("task") Task task);

    @Query("SELECT COALESCE(SUM(w.hoursWorked), 0) FROM WorkLog w WHERE w.task.project = :project")
    BigDecimal sumHoursByProject(@Param("project") Project project);
}
