package com.warehouse.service;

import com.warehouse.entity.User;
import com.warehouse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 用户业务逻辑服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService implements UserDetailsService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Spring Security用户详情加载
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
    }
    
    /**
     * 用户认证
     * @param username 用户名
     * @param password 密码
     * @return 认证成功的用户信息
     */
    public Optional<User> authenticate(String username, String password) {
        log.info("用户认证: {}", username);
        
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                log.info("用户认证成功: {}", username);
                return Optional.of(user);
            }
        }
        
        log.warn("用户认证失败: {}", username);
        return Optional.empty();
    }
    
    /**
     * 创建新用户
     * @param username 用户名
     * @param password 密码
     * @param role 角色
     * @return 创建的用户
     */
    public User createUser(String username, String password, User.UserRole role) {
        log.info("创建用户: {}, 角色: {}", username, role);
        
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在: " + username);
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        
        User savedUser = userRepository.save(user);
        log.info("用户创建成功: ID={}, 用户名={}", savedUser.getId(), savedUser.getUsername());
        
        return savedUser;
    }
    
    /**
     * 根据ID查找用户
     * @param id 用户ID
     * @return 用户信息
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户信息
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * 获取所有用户
     * @return 用户列表
     */
    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * 分页获取所有用户
     * @param pageable 分页参数
     * @return 用户分页列表
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<User> findAllUsers(org.springframework.data.domain.Pageable pageable) {
        return userRepository.findAll(pageable);
    }
    
    /**
     * 根据角色查找用户
     * @param role 用户角色
     * @return 用户列表
     */
    @Transactional(readOnly = true)
    public List<User> findByRole(User.UserRole role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param newPassword 新密码
     */
    public void updatePassword(Long userId, String newPassword) {
        log.info("更新用户密码: ID={}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("用户密码更新成功: ID={}", userId);
    }
    
    /**
     * 删除用户
     * @param userId 用户ID
     */
    public void deleteUser(Long userId) {
        log.info("删除用户: ID={}", userId);
        
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("用户不存在: " + userId);
        }
        
        // 检查是否为最后一个管理员
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getRole() == User.UserRole.ADMIN) {
            long adminCount = userRepository.countAdminUsers();
            if (adminCount <= 1) {
                throw new IllegalStateException("不能删除最后一个管理员账户");
            }
        }
        
        userRepository.deleteById(userId);
        log.info("用户删除成功: ID={}", userId);
    }
    
    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    /**
     * 根据用户名模糊搜索用户
     * @param username 用户名关键字
     * @return 用户列表
     */
    @Transactional(readOnly = true)
    public List<User> findByUsernameContaining(String username) {
        return userRepository.findByUsernameContaining(username);
    }
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param username 新用户名
     * @param email 新邮箱
     * @return 更新后的用户
     */
    public User updateUser(Long userId, String username, String email) {
        log.info("更新用户信息: ID={}, 用户名={}, 邮箱={}", userId, username, email);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        // 检查用户名是否已被其他用户使用
        if (!user.getUsername().equals(username) && userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在: " + username);
        }
        
        user.setUsername(username);
        user.setEmail(email);
        
        User savedUser = userRepository.save(user);
        log.info("用户信息更新成功: ID={}", savedUser.getId());
        
        return savedUser;
    }
    
    /**
     * 获取用户统计信息
     * @return 用户统计信息
     */
    @Transactional(readOnly = true)
    public UserStatistics getStatistics() {
        long totalUsers = userRepository.count();
        long adminCount = userRepository.countAdminUsers();
        long userCount = totalUsers - adminCount;
        
        return new UserStatistics(totalUsers, adminCount, userCount);
    }
    
    /**
     * 用户统计信息
     */
    public static class UserStatistics {
        private final long totalUsers;
        private final long adminUsers;
        private final long regularUsers;
        
        public UserStatistics(long totalUsers, long adminUsers, long regularUsers) {
            this.totalUsers = totalUsers;
            this.adminUsers = adminUsers;
            this.regularUsers = regularUsers;
        }
        
        public long getTotalUsers() {
            return totalUsers;
        }
        
        public long getAdminUsers() {
            return adminUsers;
        }
        
        public long getRegularUsers() {
            return regularUsers;
        }
    }
}