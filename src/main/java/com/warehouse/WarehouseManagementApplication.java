package com.warehouse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 智能仓储管理系统主应用程序
 * 
 * @author System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaRepositories
public class WarehouseManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarehouseManagementApplication.class, args);
        System.out.println("\n==================================");
        System.out.println("智能仓储管理系统启动成功!");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("API文档: http://localhost:8080/swagger-ui.html");
        System.out.println("==================================");
    }
}