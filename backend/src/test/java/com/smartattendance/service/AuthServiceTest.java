package com.smartattendance.service;

import com.smartattendance.dto.LoginRequest;
import com.smartattendance.dto.LoginResponse;
import com.smartattendance.entity.Role;
import com.smartattendance.entity.User;
import com.smartattendance.exception.InvalidCredentialsException;
import com.smartattendance.repository.StudentRepository;
import com.smartattendance.repository.UserRepository;
import com.smartattendance.security.CustomUserDetailsService;
import com.smartattendance.security.JwtUtil;
import com.smartattendance.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User adminUser;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L)
                .name("System Administrator")
                .email("admin@example.com")
                .password("hashed")
                .role(Role.ADMIN)
                .build();
    }

    @Test
    void login_succeeds_withValidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@example.com");
        request.setPassword("Admin@123");

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(adminUser));

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("admin@example.com").password("hashed").authorities("ROLE_ADMIN").build();
        when(userDetailsService.loadUserByUsername("admin@example.com")).thenReturn(userDetails);
        when(jwtUtil.generateToken(any(), any(), anyString())).thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(request);

        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("ADMIN", response.getRole());
        assertEquals("admin@example.com", response.getEmail());
    }

    @Test
    void login_throwsInvalidCredentials_whenAuthenticationFails() {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@example.com");
        request.setPassword("wrongpassword");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }
}
