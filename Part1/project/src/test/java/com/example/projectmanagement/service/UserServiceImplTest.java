package com.example.projectmanagement.service;

import com.example.projectmanagement.dto.request.UserRequest;
import com.example.projectmanagement.dto.response.UserResponse;
import com.example.projectmanagement.exception.BusinessException;
import com.example.projectmanagement.mapper.UserMapper;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, userMapper, passwordEncoder);
    }

    @Test
    void createEncodesPasswordBeforeSaving() {
        UserRequest request = new UserRequest("freshUser", "Passcode777", UserRole.MANAGER);
        String encoded = "ENCODED-" + UUID.randomUUID();
        given(userRepository.existsByUsername("freshUser")).willReturn(false);
        given(passwordEncoder.encode("Passcode777")).willReturn(encoded);
        given(userRepository.save(any(User.class))).willAnswer(inv -> {
            User stored = inv.getArgument(0);
            stored.setId(44L);
            stored.setPublicId("pid-44");
            return stored;
        });
        given(userMapper.toResponse(any(User.class))).willReturn(new UserResponse("pid-44", "freshUser", UserRole.MANAGER));

        UserResponse response = userService.create(request);

        assertEquals("freshUser", response.getUsername());
        assertEquals(UserRole.MANAGER, response.getRole());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(encoded, userCaptor.getValue().getPassword());
    }

    @Test
    void createRejectsDuplicatedUsername() {
        UserRequest request = new UserRequest("duplicate", "AnyPassword1", UserRole.EMPLOYEE);
        given(userRepository.existsByUsername("duplicate")).willReturn(true);

        assertThrows(BusinessException.class, () -> userService.create(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateReplacesCredentials() {
        User existing = new User(5L, "pub-5", "old", "stored", UserRole.EMPLOYEE);
        UserRequest request = new UserRequest("renewed", "SecretPass9", UserRole.ADMIN);
        given(userRepository.findByPublicId("pub-5")).willReturn(Optional.of(existing));
        given(userRepository.existsByUsername("renewed")).willReturn(false);
        given(passwordEncoder.encode("SecretPass9")).willReturn("encodedValue");
        given(userRepository.save(existing)).willReturn(existing);
        given(userMapper.toResponse(existing)).willReturn(new UserResponse("pub-5", "renewed", UserRole.ADMIN));

        UserResponse response = userService.update("pub-5", request);

        assertEquals("renewed", response.getUsername());
        verify(passwordEncoder).encode("SecretPass9");
    }
}
