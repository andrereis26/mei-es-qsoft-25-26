package com.example.projectmanagement.UserTests;

import com.example.projectmanagement.dto.request.UserRequest;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.impl.UserServiceImpl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
public class UserServiceImplTestDetroit {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void createEncodesPasswordBeforeSaving_Detroit() {

        UserRequest request = new UserRequest("freshUser", "Passcode777", UserRole.MANAGER);

        UserResponse response = userService.create(request);

        assertEquals("freshUser", response.getUsername());
        assertEquals(UserRole.MANAGER, response.getRole());

        Optional<User> savedUserOpt = userRepository.findByUsername("freshUser");

        assertTrue(savedUserOpt.isPresent(), "The user should exist in the database");

        User savedUser = savedUserOpt.get();

        assertEquals("freshUser", savedUser.getUsername());
        assertEquals(UserRole.MANAGER, savedUser.getRole());

        assertNotEquals("Passcode777", savedUser.getPassword(), "The password should not be in plain text");

        assertTrue(passwordEncoder.matches("Passcode777", savedUser.getPassword()),
                "The encoded password stored in the database should match the original password");
    }

    @Test
    void createRejectsDuplicatedUsername_Detroit() {
        User existing = new User(1L, "pub-1","duplicate", passwordEncoder.encode("ExistingPass"), UserRole.EMPLOYEE);
        userRepository.save(existing);

        UserRequest request = new UserRequest("duplicate", "AnyPassword1", UserRole.EMPLOYEE);

        BusinessException exception = assertThrows(BusinessException.class,() -> userService.create(request));

        
        assertEquals("Username already exists", exception.getMessage());
    }

}