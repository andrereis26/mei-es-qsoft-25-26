package com.example.projectmanagement.repository;

import com.example.projectmanagement.model.Project;
import com.example.projectmanagement.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByPublicId(String publicId);

    List<Task> findAllByProject(Project project);

    boolean existsByTitleAndProject(String title, Project project);

    Optional<Task> findByTitleAndProject(String title, Project project);
}
