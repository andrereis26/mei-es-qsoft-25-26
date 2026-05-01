package com.example.projectmanagement.service;

import com.example.projectmanagement.config.JwtProperties;
import com.example.projectmanagement.dto.request.LoginRequest;
import com.example.projectmanagement.dto.response.AuthResponse;
import com.example.projectmanagement.model.User;
import com.example.projectmanagement.model.enums.UserRole;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.security.JwtService;
import com.example.projectmanagement.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    private JwtProperties jwtProperties;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setExpiration(7410L);
        authService = new AuthServiceImpl(authenticationManager, jwtService, jwtProperties, userRepository);
    }

    @Test
    void loginGeneratesTokenWithRole() {
        LoginRequest request = new LoginRequest("deltaUser", "samplePass");
        Authentication authentication = mock(Authentication.class);
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername("deltaUser")
                .password("secret")
                .roles("ADMIN")
                .build();

        given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .willReturn(authentication);
        given(authentication.getPrincipal()).willReturn(principal);
        given(jwtService.generateToken(principal)).willReturn("encodedToken");
        given(userRepository.findByUsername("deltaUser"))
                .willReturn(Optional.of(new User(9L, "pub-9", "deltaUser", "hash", UserRole.ADMIN)));

        AuthResponse response = authService.login(request);

        assertEquals("encodedToken", response.getAccessToken());
        assertEquals(7410L, response.getExpiresIn());
        assertEquals("ADMIN", response.getRole());

        ArgumentCaptor<UsernamePasswordAuthenticationToken> tokenCaptor = ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(tokenCaptor.capture());
        assertEquals("deltaUser", tokenCaptor.getValue().getPrincipal());
    }

    @Test
    void loginFailsWhenUserRecordMissing() {
        LoginRequest request = new LoginRequest("ghost", "anything");
        Authentication authentication = mock(Authentication.class);
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername("ghost")
                .password("hidden")
                .roles("EMPLOYEE")
                .build();

        given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .willReturn(authentication);
        given(authentication.getPrincipal()).willReturn(principal);
        given(jwtService.generateToken(principal)).willReturn("token");
        given(userRepository.findByUsername("ghost")).willReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> authService.login(request));
    }
}
