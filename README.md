# 智能仓储管理系统 (Warehouse Management System)

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📋 项目简介

智能仓储管理系统是一个基于Spring Boot和现代Web技术开发的企业级仓储管理解决方案。系统提供了完整的库存管理、商品管理、用户管理和权限控制功能，适用于中小型企业的仓储管理需求。

## ✨ 核心功能

### 🔐 用户管理
- **多角色权限控制**：管理员、经理、操作员、普通用户四级权限
- **用户认证**：基于JWT的安全认证机制
- **用户操作**：注册、登录、密码重置、账户启用/禁用

### 📦 商品管理
- **商品信息管理**：商品增删改查、编码管理
- **库存监控**：实时库存查看、安全库存预警
- **商品搜索**：支持关键词搜索和分类筛选
- **库存统计**：低库存、零库存商品统计

### 📊 库存管理
- **出入库操作**：支持商品入库、出库操作记录
- **操作历史**：完整的库存变动历史追踪
- **数据统计**：库存分布、出入库趋势分析
- **预警系统**：库存不足自动预警提醒

### 🛡️ 安全特性
- **JWT认证**：无状态的安全认证
- **角色权限**：基于Spring Security的细粒度权限控制
- **数据加密**：密码BCrypt加密存储
- **CORS配置**：跨域请求安全配置

## 🛠️ 技术栈

### 后端技术
- **框架**：Spring Boot 3.2.0
- **安全**：Spring Security + JWT
- **数据库**：Spring Data JPA + MySQL 8.0
- **构建工具**：Maven 3.x
- **Java版本**：JDK 17

### 前端技术
- **基础**：HTML5 + CSS3 + JavaScript (ES6+)
- **样式**：Tailwind CSS + 自定义样式
- **交互**：原生JavaScript + Fetch API
- **图标**：Font Awesome

### 开发工具
- **IDE**：支持Eclipse、IntelliJ IDEA、VS Code
- **数据库**：MySQL Workbench / phpMyAdmin
- **API测试**：Postman / Swagger UI

## 🚀 快速开始

### 环境要求
- JDK 17 或更高版本
- Maven 3.6 或更高版本
- MySQL 8.0 或更高版本
- Git

### 安装步骤

1. **克隆项目**
```bash
git clone https://github.com/your-username/warehouse-management-java.git
cd warehouse-management-java
```

2. **配置数据库**
```sql
-- 创建数据库
CREATE DATABASE warehouse_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户（可选）
CREATE USER 'warehouse_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON warehouse_management.* TO 'warehouse_user'@'localhost';
FLUSH PRIVILEGES;
```

3. **修改配置文件**
编辑 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/warehouse_management
    username: warehouse_user
    password: your_password
```

4. **编译和运行**
```bash
# 使用Maven编译
./mvnw clean compile

# 运行应用
./mvnw spring-boot:run

# 或者打包后运行
./mvnw clean package -DskipTests
java -jar target/warehouse-management-1.0.0.jar
```

5. **访问应用**
- 应用地址：http://localhost:8080
- 登录页面：http://localhost:8080/login.html
- 主页面：http://localhost:8080/index.html

### 默认账户
系统启动后会自动创建以下测试账户：

| 角色 | 用户名 | 密码 | 权限说明 |
|------|--------|------|----------|
| 管理员 | admin | admin123 | 全部功能权限 |
| 经理 | manager | manager123 | 商品和库存管理 |
| 操作员 | operator | operator123 | 库存操作权限 |
| 用户 | user | 123456 | 基础查看权限 |

## 📁 项目结构

```
warehouse-management-java/
├── src/
│   ├── main/
│   │   ├── java/com/warehouse/
│   │   │   ├── config/          # 配置类
│   │   │   ├── controller/      # 控制器层
│   │   │   ├── dto/            # 数据传输对象
│   │   │   ├── entity/         # 实体类
│   │   │   ├── exception/      # 异常处理
│   │   │   ├── repository/     # 数据访问层
│   │   │   ├── security/       # 安全配置
│   │   │   ├── service/        # 业务逻辑层
│   │   │   └── WarehouseApplication.java
│   │   └── resources/
│   │       ├── static/         # 静态资源
│   │       │   ├── js/         # JavaScript文件
│   │       │   ├── index.html  # 主页面
│   │       │   └── login.html  # 登录页面
│   │       └── application.yml # 配置文件
│   └── test/                   # 测试代码
├── target/                     # 编译输出
├── pom.xml                     # Maven配置
└── README.md                   # 项目说明
```

## 🔧 配置说明

### 数据库配置
系统支持MySQL生产环境和H2内存数据库测试环境：

**生产环境 (application.yml)**
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/warehouse_management
    username: your_username
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
```

**测试环境 (application-test.yml)**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
```

### JWT配置
```yaml
jwt:
  secret: your-secret-key-here
  expiration: 86400000  # 24小时
```

## 🧪 测试

```bash
# 运行所有测试
./mvnw test

# 运行特定测试类
./mvnw test -Dtest=UserServiceTest

# 生成测试报告
./mvnw surefire-report:report
```

## 📦 部署

### JAR包部署
```bash
# 打包
./mvnw clean package -DskipTests

# 运行
java -jar target/warehouse-management-1.0.0.jar

# 指定配置文件
java -jar target/warehouse-management-1.0.0.jar --spring.profiles.active=prod
```

### Docker部署
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/warehouse-management-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系方式

- 项目维护者：[Your Name]
- 邮箱：your.email@example.com
- 项目链接：https://github.com/your-username/warehouse-management-java

## 🙏 致谢

感谢以下开源项目的支持：
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [MySQL](https://www.mysql.com/)
- [Tailwind CSS](https://tailwindcss.com/)
- [Font Awesome](https://fontawesome.com/)

---

⭐ 如果这个项目对您有帮助，请给它一个星标！