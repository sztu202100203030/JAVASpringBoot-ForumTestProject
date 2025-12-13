# ForumTest 论坛系统

# 项目简介

ForumTest 是一个全栈论坛系统，采用前后端分离架构。后端使用 Spring Boot 3.5.6 + Java 21 构建 RESTful API，前端使用 React 18 + TypeScript + Vite 构建单页应用。系统支持用户注册登录、帖子发布、评论回复、板块管理等完整的论坛功能。

# 技术栈

### 后端

- **框架**: Spring Boot 3.5.6
- **语言**: Java 21
- **数据库**: MySQL 5.7+
- **ORM**: Spring Data JPA / Hibernate
- **安全**: Spring Security + JWT
- **工具库**: 
  - MapStruct (对象映射)
  - Lombok (简化代码)
  - Spring AOP (日志切面)

### 前端

- **框架**: React 18.2.0
- **语言**: TypeScript 5.3.3
- **构建工具**: Vite 5.0.8
- **路由**: React Router 6.20.0
- **HTTP 客户端**: Axios 1.6.2

# 快速开始

## 环境要求

- **JDK**: 21 或更高版本
- **Node.js**: 16+ (推荐 18+)
- **MySQL**: 5.7+ 或 8.0+
- **Maven**: 3.6+ (或使用项目自带的 Maven Wrapper)

## 项目运行

### 1. 克隆项目

```bash
git clone https://github.com/sztu202100203030/JAVASpringBoot-ForumTestProject.git
cd ForumTest
```

### 2. 数据库配置

#### 创建数据库

```sql
CREATE DATABASE luntan DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 配置数据库连接

编辑 `src/main/resources/application.properties`，修改数据库连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/luntan?serverTimezone=UTC
spring.datasource.username=your_username
spring.datasource.password=your_password
```

>  **注意**: 默认配置 `hibernate.hbm2ddl.auto=create-drop` 会在每次启动时清空数据库。如需保留数据，请改为 `update` 或 `none`。

### 3. 运行后端

#### 方式一：使用 Maven Wrapper（推荐）

```bash
# Windows
.\mvnw spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

#### 方式二：使用 Maven（需全局安装）

```bash
mvn clean package
java -jar target/ForumTest-0.0.1-SNAPSHOT.jar
```

#### 方式三：使用 IDE

- 在 IntelliJ IDEA 中直接运行 `ForumTestApplication` 主类

后端默认运行在 `http://localhost:8080`

### 4. 运行前端

+ 进入frontend文件夹 

  ```
  cd frontend
  npm install
  npm run dev
  ```

+ 默认运行端口：`http://localhost:3000`

### 5.访问应用

打开浏览器访问 `http://localhost:3000`

**测试账号**

系统启动时会自动创建以下测试账号（com.example.forumtest.config.DataInitializer类中）：

| 角色     | 邮箱              | 密码     | 说明         |
| -------- | ----------------- | -------- | ------------ |
| 管理员   | admin@example.com | admin123 | 拥有所有权限 |
| 普通用户 | user@example.com  | 123456   | 普通用户权限 |

其他测试用户：

- john@example.com / password123
- jane@example.com / password123
- alice@example.com / password123
- bob@example.com / password123
- charlie@example.com / password123
- david@example.com / password123

# 项目结构

```
ForumTest/
├── src/main/java/com/example/forumtest/
│   ├── annotation/          # 自定义注解（@Loggable, @RequireAdmin等）
│   ├── aspect/              # AOP 切面（日志切面）
│   ├── config/              # 配置类（Security, CORS, 数据初始化）
│   ├── controller/          # REST 控制器
│   ├── dto/                 # 数据传输对象
│   │   ├── request/         # 请求 DTO
│   │   └── response/        # 响应 DTO
│   ├── exception/           # 异常处理
│   ├── filter/              # 过滤器（JWT 认证过滤器）
│   ├── mapper/              # MapStruct 映射器
│   ├── pojo/                # 实体类（User, Post, Comment, Forum等）
│   ├── repository/          # 数据访问层
│   ├── security/             # 安全相关（UserDetails, SecurityUtil）
│   ├── service/             # 业务逻辑层
│   └── util/                # 工具类（JWT工具）
├── src/main/resources/
│   └── application.properties  # 应用配置
├── frontend/
│   ├── src/
│   │   ├── api/             # API 调用封装
│   │   ├── components/      # React 组件
│   │   ├── context/         # Context（AuthContext）
│   │   ├── pages/           # 页面组件
│   │   └── types/           # TypeScript 类型定义
│   ├── package.json
│   └── vite.config.ts
├── pom.xml                   # Maven 配置
└── README.md
```

