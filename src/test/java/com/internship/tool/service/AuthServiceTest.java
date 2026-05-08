package com.internship.tool.service;

import com.internship.tool.dto.JwtRefreshRequest;
import com.internship.tool.dto.JwtResponse;
import com.internship.tool.dto.LoginRequest;
import com.internship.tool.dto.SignupRequest;
import com.internship.tool.entity.Role;
import com.internship.tool.entity.User;
import com.internship.tool.exception.BadRequestException;
import com.internship.tool.repository.UserRepository;
import com.internship.tool.security.JwtTokenProvider;
import com.internship.tool.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setRole(Role.ROLE_USER);
    }

    @Test
    void shouldAuthenticateUserAndReturnJwtResponse() {
        LoginRequest request = new LoginRequest();
        request.setUsernameOrEmail("testuser");
        request.setPassword("password");

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(UserPrincipal.create(user));
        when(tokenProvider.generateToken(any(UserPrincipal.class))).thenReturn("token-value");

        JwtResponse response = authService.authenticateUser(request);

        assertNotNull(response);
        assertEquals("token-value", response.getAccessToken());
        verify(authenticationManager).authenticate(any());
    }

    @Test
    void shouldThrowBadRequestWhenUsernameTaken() {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser");
        signup.setEmail("test2@example.com");
        signup.setPassword("password123");
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.registerUser(signup));
    }

    @Test
    void shouldThrowBadRequestWhenRefreshTokenInvalid() {
        JwtRefreshRequest refreshRequest = new JwtRefreshRequest();
        refreshRequest.setRefreshToken("bad-token");

        when(tokenProvider.validateToken("bad-token")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.refreshToken(refreshRequest));
    }
}
