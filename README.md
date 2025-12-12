# ForumTest 论坛系统

# 项目简介

这是一个基于 Spring Boot + Vue.js 的全栈论坛系统。后端使用 Spring Boot 构建 RESTful API，前端使用 Vue 3 + TypeScript + Vite。

# 快速开始

## 环境要求

JDK: 1.8 或更高版本

Maven: 3.6 或更高版本

Node.js: 16.x 或更高版本（仅前端需要）

数据库: mysql数据库

## 方式一：仅运行后端

1. 克隆项目
   git clone https://github.com/sztu202100203030/JAVASpringBoot-ForumTestProject.git

2. 进入文件夹修改配置文件

   cd JAVASpringBoot-ForumTestProject

   编辑 src/main/resources/application.properties文件

   spring.datasource.url=jdbc:mysql://localhost:3306/forum_test?useSSL=false&serverTimezone=UTC-----将forum_test改为自己的数据库名

   spring.datasource.username=root  ----你的mysql用户名

   spring.datasource.password=your_password ----你的mysql密码

3. 使用mvn运行  mvn spring-boot:run

4. 访问应用http://localhost:8080

## 方式二：运行完整前后端

+ 后端运行方式同上
+ 运行前端
  +    进入frontend文件夹  cd JAVASpringBoot-ForumTestProject/frontend
  +    npm install          # 安装依赖（首次运行需要）
  +    npm run dev          # 启动开发服务器
+ 访问应用
  + 前端页面: http://localhost:3000
  + 后端API: http://localhost:8080

# 端口配置

默认端口：

1. 后端: 8080
2. 前端: 3000

修改端口：

1. 修改后端端口
   - 修改application.properties中的server.port=9090 //自己指定
2. 前端端口在 frontend/vite.config.ts 中修改

## 项目结构

```
ForumTest/
├── src/main/java/com/example/forumtest/
│   ├── controller/     # 控制器层
│   ├── service/        # 业务逻辑层
│   ├── repository/     # 数据访问层
│   ├── pojo/          # 实体类
│   └── ForumTestApplication.java  # 主启动类
├── src/main/resources/
│   ├── application.properties      # 主配置文件
│   ├── application.properties.example  # 配置示例
│   └── static/        # 静态资源
├── frontend/          # Vue.js 前端项目
│   ├── src/          # 前端源代码
│   ├── package.json   # 前端依赖
│   └── vite.config.ts # Vite 配置
└── pom.xml           # Maven 依赖管理
```

## 技术栈

### 后端

- **Spring Boot 2.x** - 后端框架
- **Spring Data JPA** - 数据持久层
- **MySQL** - 生产数据库
- **Spring Security** - 安全认证
- **Spring Boot DevTools** - 开发工具

### 前端

- **Vue 3** - 前端框架
- **TypeScript** - 类型安全
- **Vite** - 构建工具
- **Vue Router** - 路由管理
- **Axios** - HTTP 客户端
- **Element Plus** - UI 组件库
