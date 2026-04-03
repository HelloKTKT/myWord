# myWord 博客系统

## 项目介绍

myWord 是一个功能完整的博客系统，采用前后端分离架构，提供了文章管理、用户认证、评论管理等核心功能。系统设计简洁美观，用户体验良好，同时具备完善的后台管理功能，全程使用AI进行开发。

## 技术栈

### 前端技术
- **框架**: Vue 3 + Vite
- **状态管理**: Pinia
- **路由**: Vue Router
- **UI 组件库**: Element Plus
- **HTTP 客户端**: Axios
- **富文本编辑器**: WangEditor
- **Markdown 解析**: marked
- **代码高亮**: highlight.js

### 后端技术
- **框架**: Spring Boot 3.2.0
- **安全框架**: Spring Security
- **数据访问**: Spring Data JPA
- **数据库**: MySQL (生产环境) / H2 (开发环境)
- **认证**: JWT
- **工具库**: Lombok, Commons IO

## 功能特性

### 核心功能
- **用户认证**: 基于 JWT 的登录认证系统
- **文章管理**: 创建、编辑、查看、删除文章
- **富文本编辑**: 支持图文混排的富文本编辑器
- **Markdown 支持**: 支持 Markdown 格式的文章
- **评论系统**: 文章评论功能
- **分类管理**: 文章分类管理
- **附件管理**: 支持文件上传和管理

### 后台管理
- **用户管理**: 管理系统用户
- **文章管理**: 批量管理文章
- **分类管理**: 管理文章分类
- **评论管理**: 管理用户评论
- **部门资产管理**: 管理部门资产
- **设备台账管理**: 管理设备信息

## 项目结构

```
myWord/
├── backend/            # 后端 Spring Boot 项目
│   ├── src/main/java/com/myword/  # 后端代码
│   │   ├── config/     # 配置类
│   │   ├── controller/ # 控制器
│   │   ├── entity/     # 实体类
│   │   ├── repository/ # 数据访问层
│   │   ├── service/    # 服务层
│   │   ├── util/       # 工具类
│   │   └── BackendApplication.java # 应用入口
│   ├── src/main/resources/ # 资源文件
│   └── pom.xml         # Maven 配置文件
├── src/                # 前端 Vue 项目
│   ├── components/     # 组件
│   ├── stores/         # Pinia 状态管理
│   ├── views/          # 页面视图
│   │   ├── Home.vue    # 首页
│   │   ├── Login.vue   # 登录页
│   │   ├── Admin.vue   # 后台管理
│   │   ├── Article.vue # 文章详情
│   │   └── Edit.vue    # 文章编辑
│   ├── App.vue         # 应用根组件
│   ├── main.js         # 应用入口
│   └── style.css       # 全局样式
├── dist/               # 前端构建产物
├── index.html          # 前端入口 HTML
├── package.json        # NPM 配置文件
└── vite.config.js      # Vite 配置文件
```

## 快速开始

### 环境要求
- **前端**: Node.js 16+、npm 7+
- **后端**: JDK 17+、Maven 3.6+
- **数据库**: MySQL 8.0+ (生产环境)

### 前端部署

1. 安装依赖

```bash
npm install
```

2. 开发模式运行

```bash
npm run dev
```

3. 构建生产版本

```bash
npm run build
```

### 后端部署

1. 配置数据库

在 `backend/src/main/resources/application.properties` 中配置数据库连接信息：

```properties
# 数据库连接配置
spring.datasource.url=jdbc:mysql://localhost:3306/myword?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=123456

# JPA 配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

2. 编译构建

```bash
cd backend
mvn clean package
```

3. 运行应用

```bash
java -jar target/backend-1.0-SNAPSHOT.jar
```

## 系统功能

### 前端页面

1. **首页** (`/`): 展示文章列表，支持分页和分类筛选
2. **登录页** (`/login`): 用户登录界面
3. **文章详情** (`/article/:id`): 查看文章内容和评论
4. **文章编辑** (`/edit/:id`): 编辑已有文章
5. **新建文章** (`/new`): 创建新文章
6. **后台管理** (`/admin`): 管理系统各项功能

### 后端 API

- **用户管理**: `/api/users`
- **文章管理**: `/api/articles`
- **分类管理**: `/api/categories`
- **评论管理**: `/api/comments`
- **附件管理**: `/api/attachments`
- **部门资产管理**: `/api/department-assets`
- **设备台账管理**: `/api/equipment-ledgers`

## 安全特性

- **JWT 认证**: 使用 JSON Web Token 进行用户认证
- **密码加密**: 用户密码使用 Spring Security 进行加密存储
- **权限控制**: 基于角色的访问控制
- **CORS 配置**: 支持跨域请求

## 开发指南

### 前端开发

1. 组件开发: 在 `src/components/` 目录下创建新组件
2. 页面开发: 在 `src/views/` 目录下创建新页面
3. 状态管理: 在 `src/stores/` 目录下创建 Pinia store
4. 路由配置: 在 `src/main.js` 中配置路由

### 后端开发

1. 实体类: 在 `backend/src/main/java/com/myword/entity/` 目录下创建
2. 控制器: 在 `backend/src/main/java/com/myword/controller/` 目录下创建
3. 服务层: 在 `backend/src/main/java/com/myword/service/` 目录下创建
4. 数据访问: 在 `backend/src/main/java/com/myword/repository/` 目录下创建

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request 来改进这个项目。

## 联系方式

如有问题或建议，请联系项目维护者。