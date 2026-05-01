package com.example.projectmanagement.UserTests;

import com.example.projectmanagement.dto.request.UserRequest;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.mapper.UserMapper;
import com.example.projectmanagement.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserLondonTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserServiceImpl(userRepository, userMapper, passwordEncoder);
    }

    @Test
    void updateUserRole_ChangesRoleAndPersists() {
        // Arrange
        User existing = new User(601L, "pub-601", "worker", "pwd", UserRole.EMPLOYEE);
        UserRequest request = new UserRequest("worker", "pwd", UserRole.ADMIN);

        when(userRepository.findByPublicId("pub-601")).thenReturn(Optional.of(existing));
        when(userRepository.existsByUsername("worker")).thenReturn(false);
        when(passwordEncoder.encode("pwd")).thenReturn("encodedPwd");
        when(userRepository.save(any(User.class))).thenReturn(existing);
        when(userMapper.toResponse(any(User.class))).thenReturn(new UserResponse("pub-601", "worker", UserRole.ADMIN));

        // Act
        UserResponse response = userService.update("pub-601", request);

        // Assert
        assertEquals(UserRole.ADMIN, response.getRole());
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(UserRole.ADMIN, userCaptor.getValue().getRole());
    }
}