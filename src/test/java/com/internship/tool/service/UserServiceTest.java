package com.internship.tool.service;

import com.internship.tool.dto.UserProfile;
import com.internship.tool.entity.Role;
import com.internship.tool.entity.User;
import com.internship.tool.exception.ResourceNotFoundException;
import com.internship.tool.repository.UserRepository;
import com.internship.tool.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("analyst");
        user.setEmail("analyst@vendor-monitor.local");
        user.setRole(Role.ROLE_USER);
    }

    @Test
    void shouldReturnUserProfileForExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserPrincipal principal = UserPrincipal.create(user);
        UserProfile profile = userService.getProfile(principal);

        assertEquals("analyst", profile.getUsername());
        assertEquals(Role.ROLE_USER, profile.getRole());
    }

    @Test
    void shouldThrowNotFoundWhenUserMissing() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        User missingUser = new User();
        missingUser.setId(2L);
        missingUser.setUsername("missing");
        missingUser.setEmail("missing@example.com");
        missingUser.setRole(Role.ROLE_USER);
        UserPrincipal principal = UserPrincipal.create(missingUser);

        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile(principal));
    }
}
