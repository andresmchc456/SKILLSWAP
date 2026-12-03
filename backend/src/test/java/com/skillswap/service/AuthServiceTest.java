package com.skillswap.service;

import com.skillswap.dto.AuthDtos;
import com.skillswap.dto.UserDtos;
import com.skillswap.entity.Role;
import com.skillswap.entity.User;
import com.skillswap.exception.BadRequestException;
import com.skillswap.repository.UserRepository;
import com.skillswap.security.CustomUserDetailsService;
import com.skillswap.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private CustomUserDetailsService userDetailsService;
    @Mock private UserService userService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_success_returnsTokenAndUser() {
        var request = new AuthDtos.RegisterRequest("Laura", "laura@skillswap.dev", "secret123", "Bio", "Bogotá");
        User savedUser = User.builder().id(1L).name("Laura").email("laura@skillswap.dev").role(Role.ROLE_USER).build();
        UserDetails userDetails = mock(UserDetails.class);
        UserDtos.UserResponse userResponse = new UserDtos.UserResponse(
                1L, "Laura", "laura@skillswap.dev", "Bio", "Bogotá", null, null, "VIRTUAL", Role.ROLE_USER, null, null
        );

        when(userRepository.existsByEmail("laura@skillswap.dev")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userDetailsService.loadUserByUsername("laura@skillswap.dev")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");
        when(userService.toResponse(savedUser)).thenReturn(userResponse);

        AuthDtos.AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.token());
        assertEquals("laura@skillswap.dev", response.user().email());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsBadRequest() {
        var request = new AuthDtos.RegisterRequest("Laura", "laura@skillswap.dev", "secret123", null, null);
        when(userRepository.existsByEmail("laura@skillswap.dev")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }
}
