package com.warehouse;

import com.warehouse.entity.User;
import com.warehouse.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 仓库管理系统测试类
 */
@DataJpaTest
@ActiveProfiles("test")
class WarehouseManagementApplicationTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    /**
     * 测试应用上下文加载
     */
    @Test
    void contextLoads() {
        // 测试Spring上下文是否正常加载
        assertNotNull(userRepository);
    }

    /**
     * 测试用户创建功能
     */
    @Test
    void testUserCreation() {
        // 创建测试用户
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setEmail("test@example.com");
        user.setRole(User.UserRole.USER);
        user.setEnabled(true);

        // 保存用户
        User savedUser = userRepository.save(user);

        // 验证保存结果
        assertNotNull(savedUser.getId());
        assertEquals("testuser", savedUser.getUsername());
        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals(User.UserRole.USER, savedUser.getRole());
        assertTrue(savedUser.isEnabled());
    }

    /**
     * 测试用户查找功能
     */
    @Test
    void testUserFinding() {
        // 创建并保存测试用户
        User user = new User();
        user.setUsername("finduser");
        user.setPassword("password123");
        user.setEmail("find@example.com");
        user.setRole(User.UserRole.USER);
        user.setEnabled(true);
        
        entityManager.persistAndFlush(user);

        // 测试按用户名查找
        User foundUser = userRepository.findByUsername("finduser").orElse(null);
        assertNotNull(foundUser);
        assertEquals("finduser", foundUser.getUsername());

        // 测试邮箱是否存在
        assertTrue(userRepository.existsByEmail("find@example.com"));
        assertFalse(userRepository.existsByEmail("notexist@example.com"));
    }

    /**
     * 测试用户统计功能
     */
    @Test
    void testUserStatistics() {
        // 创建多个测试用户
        for (int i = 0; i < 3; i++) {
            User user = new User();
            user.setUsername("user" + i);
            user.setPassword("password" + i);
            user.setEmail("user" + i + "@example.com");
            user.setRole(User.UserRole.USER);
            user.setEnabled(true);
            entityManager.persistAndFlush(user);
        }

        // 验证用户数量
        long userCount = userRepository.count();
        assertEquals(3, userCount);

        // 验证特定用户名存在
        assertTrue(userRepository.existsByUsername("user0"));
        assertTrue(userRepository.existsByUsername("user1"));
        assertTrue(userRepository.existsByUsername("user2"));
        assertFalse(userRepository.existsByUsername("user3"));
    }
}