package com.warehouse.service;

import com.warehouse.dto.LoginRequest;
import com.warehouse.dto.LoginResponse;
import com.warehouse.entity.User;
import com.warehouse.repository.UserRepository;
import com.warehouse.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务类
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    /**
     * 用户登录
     * @param request 登录请求
     * @return 登录响应
     */
    public LoginResponse authenticate(LoginRequest request) {
        log.info("用户登录尝试: {}", request.getUsername());
        
        try {
            // 使用Spring Security进行认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
            
            // 获取用户信息
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            
            // 检查用户状态
            if (!user.isEnabled()) {
                throw new IllegalStateException("用户账户已被禁用");
            }
            
            // 更新最后登录时间
            user.setLastLoginTime(LocalDateTime.now());
            userRepository.save(user);
            
            // 生成JWT令牌
            String jwtToken = jwtService.generateTokenWithUserId(user, user.getId());
            
            log.info("用户登录成功: {}, ID: {}", user.getUsername(), user.getId());
            
            return LoginResponse.success(
                    jwtToken,
                    new LoginResponse.UserInfo(
                            user.getId(),
                            user.getUsername(),
                            user.getRole().name()
                    )
            );
            
        } catch (AuthenticationException e) {
            log.warn("用户登录失败: {}, 原因: {}", request.getUsername(), e.getMessage());
            throw new IllegalArgumentException("用户名或密码错误");
        }
    }
    
    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @param email 邮箱
     * @param role 角色
     * @return 注册的用户
     */
    public User register(String username, String password, String email, User.UserRole role) {
        log.info("用户注册: {}", username);
        
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在: " + username);
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("邮箱已存在: " + email);
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setRole(role != null ? role : User.UserRole.OPERATOR);
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);
        log.info("用户注册成功: {}, ID: {}", savedUser.getUsername(), savedUser.getId());
        
        return savedUser;
    }
    
    /**
     * 刷新JWT令牌
     * @param token 原始令牌
     * @return 新的登录响应
     */
    public LoginResponse refreshToken(String token) {
        try {
            // 从令牌中提取用户名
            String username = jwtService.extractUsername(token);
            
            // 获取用户信息
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            
            // 检查用户状态
            if (!user.isEnabled()) {
                throw new IllegalStateException("用户账户已被禁用");
            }
            
            // 验证令牌
            if (!jwtService.isTokenValid(token, user)) {
                throw new IllegalArgumentException("无效的JWT令牌");
            }
            
            // 生成新令牌
            String newToken = jwtService.generateTokenWithUserId(user, user.getId());
            
            log.info("JWT令牌刷新成功: {}", username);
            
            return LoginResponse.success(
                    newToken,
                    new LoginResponse.UserInfo(
                            user.getId(),
                            user.getUsername(),
                            user.getRole().name()
                    )
            );
            
        } catch (Exception e) {
            log.warn("JWT令牌刷新失败: {}", e.getMessage());
            throw new IllegalArgumentException("令牌刷新失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证JWT令牌
     * @param token JWT令牌
     * @return 用户信息
     */
    @Transactional(readOnly = true)
    public User validateToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            
            if (!jwtService.isTokenValid(token, user)) {
                throw new IllegalArgumentException("无效的JWT令牌");
            }
            
            if (!user.isEnabled()) {
                throw new IllegalStateException("用户账户已被禁用");
            }
            
            return user;
        } catch (Exception e) {
            log.warn("JWT令牌验证失败: {}", e.getMessage());
            throw new IllegalArgumentException("令牌验证失败: " + e.getMessage());
        }
    }
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("用户修改密码: ID={}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("旧密码错误");
        }
        
        // 设置新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("用户密码修改成功: ID={}", userId);
    }
    
    /**
     * 重置密码（管理员操作）
     * @param userId 用户ID
     * @param newPassword 新密码
     */
    public void resetPassword(Long userId, String newPassword) {
        log.info("管理员重置用户密码: ID={}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("用户密码重置成功: ID={}", userId);
    }
    
    /**
     * 启用/禁用用户
     * @param userId 用户ID
     * @param enabled 是否启用
     */
    public void setUserEnabled(Long userId, boolean enabled) {
        log.info("{}用户: ID={}", enabled ? "启用" : "禁用", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        user.setEnabled(enabled);
        userRepository.save(user);
        
        log.info("用户状态更新成功: ID={}, 状态={}", userId, enabled ? "启用" : "禁用");
    }
}