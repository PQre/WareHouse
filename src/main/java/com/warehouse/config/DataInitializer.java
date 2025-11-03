package com.warehouse.config;

import com.warehouse.entity.User;
import com.warehouse.entity.Product;
import com.warehouse.repository.UserRepository;
import com.warehouse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 数据初始化器
 * 在应用启动时创建默认用户和示例数据
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeUsers();
        initializeProducts();
    }

    /**
     * 初始化默认用户
     */
    private void initializeUsers() {
        // 检查是否已存在管理员用户
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@warehouse.com");
            admin.setRole(User.UserRole.ADMIN);
            admin.setEnabled(true);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            log.info("创建默认管理员用户: admin / admin123");
        }

        // 创建经理用户（使用ADMIN角色）
        if (userRepository.findByUsername("manager").isEmpty()) {
            User manager = new User();
            manager.setUsername("manager");
            manager.setPassword(passwordEncoder.encode("manager123"));
            manager.setEmail("manager@warehouse.com");
            manager.setRole(User.UserRole.ADMIN);
            manager.setEnabled(true);
            manager.setCreatedAt(LocalDateTime.now());
            userRepository.save(manager);
            log.info("创建默认经理用户: manager / manager123");
        }

        // 创建操作员用户
        if (userRepository.findByUsername("operator").isEmpty()) {
            User operator = new User();
            operator.setUsername("operator");
            operator.setPassword(passwordEncoder.encode("operator123"));
            operator.setEmail("operator@warehouse.com");
            operator.setRole(User.UserRole.OPERATOR);
            operator.setEnabled(true);
            operator.setCreatedAt(LocalDateTime.now());
            userRepository.save(operator);
            log.info("创建默认操作员用户: operator / operator123");
        }
    }

    /**
     * 初始化示例商品数据
     */
    private void initializeProducts() {
        if (productRepository.count() == 0) {
            // 创建示例商品
            Product[] products = {
                createProduct("P001", "笔记本电脑", "高性能办公笔记本电脑", 50, 10),
                createProduct("P002", "无线鼠标", "蓝牙无线鼠标", 200, 20),
                createProduct("P003", "机械键盘", "RGB背光机械键盘", 80, 15),
                createProduct("P004", "显示器", "27寸4K显示器", 30, 5),
                createProduct("P005", "打印机", "激光打印机", 25, 3)
            };

            for (Product product : products) {
                productRepository.save(product);
            }
            
            log.info("创建了 {} 个示例商品", products.length);
        }
    }

    /**
     * 创建商品对象
     */
    private Product createProduct(String code, String name, String description, int currentStock, int safeStock) {
        Product product = new Product();
        product.setProductCode(code);
        product.setProductName(name);
        product.setDescription(description);
        product.setCurrentStock(currentStock);
        product.setSafeStock(safeStock);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return product;
    }
}