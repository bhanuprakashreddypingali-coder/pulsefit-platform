package com.pulsefit.auth;

import com.pulsefit.auth.dto.AuthRequest;
import com.pulsefit.auth.dto.AuthResponse;
import com.pulsefit.auth.dto.RegisterRequest;
import com.pulsefit.auth.entity.UserCredential;
import com.pulsefit.auth.repository.UserCredentialRepository;
import com.pulsefit.auth.service.AuthService;
import com.pulsefit.auth.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceLogicTest {

    @Mock
    private UserCredentialRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private UserCredential user;

    @BeforeEach
    void setUp() {
        user = new UserCredential("testuser", "test@pulsefit.com", "encodedPass", "ROLE_MEMBER", "FAC-DOWNTOWN");
        user.setId(1L);
    }

    @Test
    @DisplayName("User Registration succeeds and returns JWT token")
    void testRegisterUser_Success() {
        when(repository.existsByUsername("testuser")).thenReturn(false);
        when(repository.existsByEmail("test@pulsefit.com")).thenReturn(false);
        when(passwordEncoder.encode("plainPass")).thenReturn("encodedPass");
        when(repository.save(any(UserCredential.class))).thenReturn(user);
        when(jwtService.generateToken(any(), any(), any(), any())).thenReturn("mock-jwt-token");

        RegisterRequest req = new RegisterRequest("testuser", "test@pulsefit.com", "plainPass", "ROLE_MEMBER", "FAC-DOWNTOWN");
        AuthResponse res = authService.registerUser(req);

        assertNotNull(res);
        assertEquals("mock-jwt-token", res.getToken());
        assertEquals("testuser", res.getUsername());
        verify(repository, times(1)).save(any(UserCredential.class));
    }

    @Test
    @DisplayName("User Login succeeds with valid BCrypt password")
    void testAuthenticate_Success() {
        when(repository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("plainPass", "encodedPass")).thenReturn(true);
        when(jwtService.generateToken("testuser", "ROLE_MEMBER", 1L, "FAC-DOWNTOWN")).thenReturn("mock-jwt-token");

        AuthRequest req = new AuthRequest("testuser", "plainPass");
        AuthResponse res = authService.authenticate(req);

        assertNotNull(res);
        assertEquals("mock-jwt-token", res.getToken());
        assertEquals("testuser", res.getUsername());
    }

    @Test
    @DisplayName("User Login throws exception on incorrect password")
    void testAuthenticate_InvalidPassword() {
        when(repository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "encodedPass")).thenReturn(false);

        AuthRequest req = new AuthRequest("testuser", "wrongPass");
        assertThrows(IllegalArgumentException.class, () -> authService.authenticate(req));
    }
}
