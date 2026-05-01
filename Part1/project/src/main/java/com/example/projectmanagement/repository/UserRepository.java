package com.example.projectmanagement.repository;

import com.example.projectmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPublicId(String publicId);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
