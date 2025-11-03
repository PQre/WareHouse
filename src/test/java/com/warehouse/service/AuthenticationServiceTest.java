package com.warehouse.service;

import com.warehouse.entity.User;
import com.warehouse.entity.User.UserRole;
import com.warehouse.repository.UserRepository;
import com.warehouse.dto.LoginRequest;
import com.warehouse.dto.LoginResponse;
import com.warehouse.security.JwtService;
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

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AuthenticationService 单元测试
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User testUser;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setEmail("test@example.com");
        testUser.setRole(UserRole.OPERATOR);
        testUser.setEnabled(true);
        testUser.setCreatedAt(LocalDateTime.now());

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
    }

    @Test
    void testRegister_Success() {
        // Given
        String username = "newuser";
        String password = "password123";
        String email = "newuser@example.com";
        UserRole role = UserRole.OPERATOR;

        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User result = authenticationService.register(username, password, email, role);

        // Then
        assertNotNull(result);
        assertEquals(testUser.getUsername(), result.getUsername());
        verify(userRepository, times(1)).existsByUsername(username);
        verify(userRepository, times(1)).existsByEmail(email);
        verify(passwordEncoder, times(1)).encode(password);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegister_UsernameExists() {
        // Given
        String username = "existinguser";
        String password = "password123";
        String email = "newuser@example.com";
        UserRole role = UserRole.OPERATOR;

        when(userRepository.existsByUsername(username)).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> authenticationService.register(username, password, email, role)
        );
        assertEquals("用户名已存在: " + username, exception.getMessage());
        verify(userRepository, times(1)).existsByUsername(username);
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegister_EmailExists() {
        // Given
        String username = "newuser";
        String password = "password123";
        String email = "existing@example.com";
        UserRole role = UserRole.OPERATOR;

        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> authenticationService.register(username, password, email, role)
        );
        assertEquals("邮箱已存在: " + email, exception.getMessage());
        verify(userRepository, times(1)).existsByUsername(username);
        verify(userRepository, times(1)).existsByEmail(email);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testAuthenticate_Success() {
        // Given
        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(mockAuth);
        when(userRepository.findByUsername(loginRequest.getUsername()))
            .thenReturn(Optional.of(testUser));
        when(jwtService.generateTokenWithUserId(testUser, testUser.getId())).thenReturn("jwt-token");

        // When
        LoginResponse response = authenticationService.authenticate(loginRequest);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("jwt-token", response.getToken());
        assertEquals("登录成功", response.getMessage());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByUsername(loginRequest.getUsername());
        verify(jwtService, times(1)).generateTokenWithUserId(testUser, testUser.getId());
    }

    @Test
    void testAuthenticate_InvalidCredentials() {
        // Given
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Bad credentials"));

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> authenticationService.authenticate(loginRequest)
        );
        assertEquals("用户名或密码错误", exception.getMessage());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByUsername(anyString());
        verify(jwtService, never()).generateTokenWithUserId(any(User.class), anyLong());
    }

    @Test
    void testAuthenticate_UserNotFound() {
        // Given
        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(mockAuth);
        when(userRepository.findByUsername(loginRequest.getUsername()))
            .thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> authenticationService.authenticate(loginRequest)
        );
        assertEquals("用户不存在", exception.getMessage());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByUsername(loginRequest.getUsername());
        verify(jwtService, never()).generateTokenWithUserId(any(User.class), anyLong());
    }

    @Test
    void testAuthenticate_UserDisabled() {
        // Given
        testUser.setEnabled(false);
        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(mockAuth);
        when(userRepository.findByUsername(loginRequest.getUsername()))
            .thenReturn(Optional.of(testUser));

        // When & Then
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> authenticationService.authenticate(loginRequest)
        );
        assertEquals("用户账户已被禁用", exception.getMessage());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByUsername(loginRequest.getUsername());
        verify(jwtService, never()).generateTokenWithUserId(any(User.class), anyLong());
    }

    @Test
    void testValidateToken_Success() {
        // Given
        String token = "valid-jwt-token";
        when(jwtService.extractUsername(token)).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtService.isTokenValid(token, testUser)).thenReturn(true);

        // When
        User result = authenticationService.validateToken(token);

        // Then
        assertNotNull(result);
        assertEquals(testUser.getUsername(), result.getUsername());
        verify(jwtService, times(1)).extractUsername(token);
        verify(userRepository, times(1)).findByUsername("testuser");
        verify(jwtService, times(1)).isTokenValid(token, testUser);
    }

    @Test
    void testValidateToken_InvalidToken() {
        // Given
        String token = "invalid-jwt-token";
        when(jwtService.extractUsername(token)).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtService.isTokenValid(token, testUser)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> authenticationService.validateToken(token)
        );
        assertTrue(exception.getMessage().contains("令牌验证失败"));
        verify(jwtService, times(1)).extractUsername(token);
        verify(userRepository, times(1)).findByUsername("testuser");
        verify(jwtService, times(1)).isTokenValid(token, testUser);
    }

    @Test
    void testValidateToken_UserNotFound() {
        // Given
        String token = "jwt-token";
        when(jwtService.extractUsername(token)).thenReturn("nonexistentuser");
        when(userRepository.findByUsername("nonexistentuser")).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> authenticationService.validateToken(token)
        );
        assertTrue(exception.getMessage().contains("令牌验证失败"));
        verify(jwtService, times(1)).extractUsername(token);
        verify(userRepository, times(1)).findByUsername("nonexistentuser");
        verify(jwtService, never()).isTokenValid(anyString(), any(User.class));
    }
}