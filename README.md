# 个人博客系统

一个使用 Vue 3 + Nuxt 3 + Spring Boot 3 + MongoDB 构建的全栈个人博客系统。

## 目录

- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [API 文档](#api-文档)
- [部署指南](#部署指南)
- [开发指南](#开发指南)

---

## 功能特性

### 前台功能
- ✅ 文章列表展示（分页、置顶）
- ✅ 文章详情页（Markdown 渲染、代码高亮）
- ✅ 分类浏览
- ✅ 标签云
- ✅ 文章归档
- ✅ 全文搜索
- ✅ 评论系统（支持嵌套回复）
- ✅ 暗黑模式切换
- ✅ 响应式设计

### 后台功能
- ✅ 管理员登录（JWT 认证）
- ✅ 仪表盘统计
- ✅ 文章管理（CRUD、Markdown 编辑器）
- ✅ 文章草稿自动保存（离开页面提示保存，再次编辑可恢复）
- ✅ 分类管理
- ✅ 评论审核
- ✅ 站点设置

---

## 技术栈

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4+ | 渐进式 JavaScript 框架 |
| Nuxt | 3.9+ | Vue 全栈框架，支持 SSR/SSG |
| TypeScript | 5.x | 类型安全 |
| Tailwind CSS | 3.x | 原子化 CSS 框架 |
| Pinia | 2.x | Vue 状态管理 |
| VueUse | 10.x | 组合式 API 工具库 |

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17+ | 编程语言 |
| Spring Boot | 3.2+ | 后端框架 |
| Spring Security | 6.x | 安全框架 |
| Spring Data MongoDB | - | MongoDB 数据访问 |
| JWT (jjwt) | 0.12+ | JSON Web Token |
| Lombok | - | 简化代码 |

### 数据库
| 技术 | 版本 | 说明 |
|------|------|------|
| MongoDB | 6.0+ | NoSQL 文档数据库 |

### 部署
| 技术 | 说明 |
|------|------|
| Docker | 容器化 |
| Docker Compose | 容器编排 |
| Nginx | 反向代理（可选） |

---

## 项目结构

```
myBlogs/
├── blog-backend/                    # 后端项目
│   ├── src/main/java/com/blog/
│   │   ├── BlogApplication.java     # 启动类
│   │   ├── config/                  # 配置类
│   │   │   ├── SecurityConfig.java  # Spring Security 配置
│   │   │   ├── CorsConfig.java      # CORS 跨域配置
│   │   │   └── MongoConfig.java     # MongoDB 配置
│   │   ├── controller/              # 控制器层
│   │   │   ├── ArticleController.java
│   │   │   ├── CategoryController.java
│   │   │   ├── CommentController.java
│   │   │   ├── TagController.java
│   │   │   ├── ArchiveController.java
│   │   │   ├── SearchController.java
│   │   │   └── admin/               # 管理后台接口
│   │   │       ├── AuthController.java
│   │   │       ├── AdminArticleController.java
│   │   │       ├── AdminCategoryController.java
│   │   │       ├── AdminCommentController.java
│   │   │       └── DashboardController.java
│   │   ├── service/                 # 服务层
│   │   │   ├── ArticleService.java
│   │   │   ├── CategoryService.java
│   │   │   ├── CommentService.java
│   │   │   ├── AuthService.java
│   │   │   ├── DashboardService.java
│   │   │   └── impl/                # 服务实现
│   │   ├── repository/              # 数据访问层
│   │   │   ├── ArticleRepository.java
│   │   │   ├── CategoryRepository.java
│   │   │   ├── CommentRepository.java
│   │   │   ├── UserRepository.java
│   │   │   └── SiteConfigRepository.java
│   │   ├── entity/                  # 实体类
│   │   │   ├── Article.java
│   │   │   ├── Category.java
│   │   │   ├── Comment.java
│   │   │   ├── User.java
│   │   │   └── SiteConfig.java
│   │   ├── dto/                     # 数据传输对象（请求）
│   │   │   ├── LoginRequest.java
│   │   │   ├── ArticleRequest.java
│   │   │   ├── CategoryRequest.java
│   │   │   └── CommentRequest.java
│   │   ├── vo/                      # 视图对象（响应）
│   │   │   ├── ApiResponse.java
│   │   │   ├── LoginResponse.java
│   │   │   ├── ArticleVO.java
│   │   │   ├── CommentVO.java
│   │   │   └── DashboardVO.java
│   │   ├── security/                # 安全相关
│   │   │   ├── JwtUtils.java
│   │   │   └── JwtAuthenticationFilter.java
│   │   ├── exception/               # 异常处理
│   │   │   ├── BusinessException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   └── util/                    # 工具类
│   ├── src/main/resources/
│   │   └── application.yml          # 应用配置
│   ├── pom.xml                      # Maven 配置
│   └── Dockerfile                   # Docker 镜像构建
│
├── blog-frontend/                   # 前端项目
│   ├── app.vue                      # 根组件
│   ├── nuxt.config.ts               # Nuxt 配置
│   ├── tailwind.config.js           # Tailwind 配置
│   ├── package.json                 # npm 配置
│   ├── tsconfig.json                # TypeScript 配置
│   ├── assets/
│   │   └── css/
│   │       └── tailwind.css         # 全局样式
│   ├── components/                  # 组件
│   │   ├── common/
│   │   │   ├── AppHeader.vue        # 页头
│   │   │   ├── AppFooter.vue        # 页脚
│   │   │   ├── ColorModeToggle.vue  # 暗黑模式切换
│   │   │   └── SearchModal.vue      # 搜索弹窗
│   │   └── article/
│   │       ├── ArticleCard.vue      # 文章卡片
│   │       ├── ArticleContent.vue   # 文章内容渲染
│   │       ├── CommentSection.vue   # 评论区
│   │       └── CommentItem.vue      # 评论项
│   ├── composables/                 # 组合式函数
│   │   ├── useApi.ts                # API 封装
│   │   └── useAuth.ts               # 认证逻辑
│   ├── layouts/                     # 布局
│   │   ├── default.vue              # 默认布局
│   │   └── admin.vue                # 后台布局
│   ├── middleware/                  # 中间件
│   │   └── auth.ts                  # 认证中间件
│   ├── pages/                       # 页面
│   │   ├── index.vue                # 首页
│   │   ├── archives.vue             # 归档页
│   │   ├── categories.vue           # 分类列表
│   │   ├── tags.vue                 # 标签列表
│   │   ├── about.vue                # 关于页
│   │   ├── article/
│   │   │   └── [slug].vue           # 文章详情
│   │   ├── category/
│   │   │   └── [slug].vue           # 分类文章
│   │   ├── tag/
│   │   │   └── [tag].vue            # 标签文章
│   │   └── admin/                   # 后台页面
│   │       ├── login.vue            # 登录
│   │       ├── index.vue            # 仪表盘
│   │       ├── articles/
│   │       │   ├── index.vue        # 文章列表
│   │       │   └── [id].vue         # 文章编辑
│   │       ├── categories.vue       # 分类管理
│   │       ├── comments.vue         # 评论管理
│   │       └── settings.vue         # 站点设置
│   ├── types/                       # 类型定义
│   │   └── index.ts
│   └── Dockerfile                   # Docker 镜像构建
│
├── docker-compose.yml               # Docker Compose 配置
├── .gitignore                       # Git 忽略文件
└── README.md                        # 项目文档
```

---

## 环境要求

### 开发环境
- **JDK**: 17 或更高版本
- **Node.js**: 18 或更高版本
- **npm**: 9 或更高版本
- **MongoDB**: 6.0 或更高版本
- **Maven**: 3.8+ (或使用项目自带的 mvnw)

### 生产环境
- **Docker**: 20.10+
- **Docker Compose**: 2.0+

---

## 快速开始

### 方式一：本地开发

#### 1. 克隆项目
```bash
cd ~/myBlogs
```

#### 2. 启动 MongoDB

**方式 A：使用 Docker 启动**
```bash
docker run -d \
  --name blog-mongo \
  -p 27017:27017 \
  -v blog_mongo_data:/data/db \
  mongo:6.0
```

**方式 B：手动安装 MongoDB 6.0（Ubuntu 20.04）**

```bash
# 1. 导入 MongoDB 公钥
curl -fsSL https://www.mongodb.org/static/pgp/server-6.0.asc | sudo gpg --dearmor -o /usr/share/keyrings/mongodb-server-6.0.gpg

# 2. 添加 MongoDB 仓库
echo "deb [ arch=amd64,arm64 signed-by=/usr/share/keyrings/mongodb-server-6.0.gpg ] https://repo.mongodb.org/apt/ubuntu focal/mongodb-org/6.0 multiverse" | sudo tee /etc/apt/sources.list.d/mongodb-org-6.0.list

# 3. 更新并安装
sudo apt-get update
sudo apt-get install -y mongodb-org

# 4. 启动并设置开机自启
sudo systemctl start mongod
sudo systemctl enable mongod

# 5. 验证安装
mongosh --eval "db.version()"
```

**MongoDB 常用命令**
```bash
# 查看服务状态
sudo systemctl status mongod

# 停止服务
sudo systemctl stop mongod

# 重启服务
sudo systemctl restart mongod

# 连接 MongoDB Shell
mongosh
```

#### 3. 启动后端服务
```bash
cd blog-backend

# Linux/macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run

# 或者使用 IDE 运行 BlogApplication.java
```

后端启动后访问：http://localhost:8090

#### 4. 启动前端服务
```bash
cd blog-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端启动后访问：http://localhost:3000

### 方式二：Docker Compose（推荐生产环境）

```bash
cd ~/myBlogs

# 构建并启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 博客前台 | http://localhost:3000 | 访客浏览 |
| 管理后台 | http://localhost:3000/admin | 管理入口 |
| 后端 API | http://localhost:8080/api | REST API |
| MongoDB | localhost:27017 | 数据库 |

### 默认账号

首次启动时会自动创建管理员账号：

| 用户名 | 密码 |
|--------|------|
| admin | admin123 |

> ⚠️ **安全提示**：生产环境请务必修改默认密码！

---

## 配置说明

### 后端配置 (application.yml)

```yaml
server:
  port: 8080                          # 服务端口

spring:
  application:
    name: blog-backend

  data:
    mongodb:
      uri: mongodb://localhost:27017/blog  # MongoDB 连接地址
      auto-index-creation: true

  servlet:
    multipart:
      max-file-size: 10MB             # 最大上传文件大小
      max-request-size: 10MB

# JWT 配置
jwt:
  secret: your-256-bit-secret-key     # JWT 密钥（生产环境请修改）
  expiration: 86400000                # Token 过期时间（毫秒），默认24小时

# 日志配置
logging:
  level:
    root: INFO
    com.blog: DEBUG
```

### 前端配置 (nuxt.config.ts)

```typescript
export default defineNuxtConfig({
  runtimeConfig: {
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || 'http://localhost:8080/api',
    },
  },
})
```

### 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `SPRING_DATA_MONGODB_URI` | MongoDB 连接地址 | mongodb://localhost:27017/blog |
| `JWT_SECRET` | JWT 密钥 | (配置文件中的默认值) |
| `NUXT_PUBLIC_API_BASE` | 后端 API 地址 | http://localhost:8080/api |

---

## API 文档

### 公开接口（无需认证）

#### 文章相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/articles` | 获取文章列表 |
| GET | `/api/articles/{slug}` | 获取文章详情 |
| GET | `/api/categories` | 获取分类列表 |
| GET | `/api/categories/{slug}` | 获取分类信息 |
| GET | `/api/categories/{slug}/articles` | 获取分类下的文章 |
| GET | `/api/tags` | 获取所有标签 |
| GET | `/api/tags/{tag}/articles` | 获取标签下的文章 |
| GET | `/api/archives` | 获取文章归档 |
| GET | `/api/search?q={keyword}` | 搜索文章 |

#### 评论相关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/comments/{articleId}` | 获取文章评论 |
| POST | `/api/comments` | 提交评论 |

### 管理接口（需要认证）

#### 认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/admin/auth/login` | 管理员登录 |
| POST | `/api/admin/auth/logout` | 退出登录 |

#### 仪表盘

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admin/dashboard` | 获取统计数据 |

#### 文章管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admin/articles` | 获取所有文章 |
| GET | `/api/admin/articles/{id}` | 获取文章详情 |
| POST | `/api/admin/articles` | 创建文章 |
| PUT | `/api/admin/articles/{id}` | 更新文章 |
| DELETE | `/api/admin/articles/{id}` | 删除文章 |

#### 分类管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admin/categories` | 获取所有分类 |
| POST | `/api/admin/categories` | 创建分类 |
| PUT | `/api/admin/categories/{id}` | 更新分类 |
| DELETE | `/api/admin/categories/{id}` | 删除分类 |

#### 评论管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admin/comments` | 获取所有评论 |
| GET | `/api/admin/comments/pending` | 获取待审核评论 |
| POST | `/api/admin/comments/{id}/approve` | 通过评论 |
| POST | `/api/admin/comments/{id}/reject` | 拒绝评论 |
| DELETE | `/api/admin/comments/{id}` | 删除评论 |

### 请求/响应示例

#### 登录请求
```bash
POST /api/admin/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

#### 登录响应
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "username": "admin",
    "nickname": "博主",
    "avatar": null,
    "role": "ADMIN"
  }
}
```

#### 创建文章请求
```bash
POST /api/admin/articles
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "文章标题",
  "content": "# Markdown 内容\n\n这是文章正文...",
  "summary": "文章摘要",
  "categoryId": "分类ID",
  "tags": ["Vue", "前端"],
  "status": "PUBLISHED",
  "isTop": false
}
```

#### 统一响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

---

## 部署指南

### Docker 部署（推荐）

#### 1. 准备服务器
```bash
# 安装 Docker
curl -fsSL https://get.docker.com | sh

# 安装 Docker Compose
sudo apt install docker-compose-plugin
```

#### 2. 上传项目
```bash
# 将项目上传到服务器
scp -r ~/myBlogs user@server:/path/to/
```

#### 3. 配置环境变量
```bash
# 创建 .env 文件
cat > .env << EOF
JWT_SECRET=your-very-long-and-secure-secret-key-here
NUXT_PUBLIC_API_BASE=http://your-domain.com/api
EOF
```

#### 4. 启动服务
```bash
docker-compose up -d --build
```

### Nginx 反向代理配置

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端
    location / {
        proxy_pass http://localhost:3000;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }

    # 后端 API
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### HTTPS 配置（使用 Certbot）

```bash
# 安装 Certbot
sudo apt install certbot python3-certbot-nginx

# 获取证书
sudo certbot --nginx -d your-domain.com

# 自动续期
sudo certbot renew --dry-run
```

---

## 开发指南

### 后端开发

#### 添加新的 API
1. 在 `entity` 包中创建实体类
2. 在 `repository` 包中创建 Repository 接口
3. 在 `service` 包中定义 Service 接口和实现
4. 在 `controller` 包中创建 Controller
5. 根据需要创建 DTO 和 VO 类

#### 代码规范
- 使用 Lombok 简化 POJO
- Service 接口与实现分离
- 使用 `@Valid` 进行参数校验
- 统一使用 `ApiResponse` 包装响应

### 前端开发

#### 添加新页面
1. 在 `pages` 目录下创建 `.vue` 文件
2. Nuxt 会自动生成路由

#### 添加新组件
1. 在 `components` 目录下创建组件
2. 按功能分类放入子目录
3. 组件会自动导入，无需手动 import

#### 添加新的 API 调用
在 `composables/useApi.ts` 中添加新方法：
```typescript
// 在 useApi 函数中添加
newApiMethod: (params) =>
  fetchApi<ReturnType>('/endpoint', { method: 'POST', body: JSON.stringify(params) }),
```

### 常用命令

#### 后端
```bash
# 运行
./mvnw spring-boot:run

# 打包
./mvnw package -DskipTests

# 运行测试
./mvnw test
```

#### 前端
```bash
# 开发
npm run dev

# 构建
npm run build

# 预览生产构建
npm run preview

# 生成静态站点
npm run generate
```

---

## 常见问题

### Q: 后端启动失败，提示连接 MongoDB 失败？
A: 请确保 MongoDB 服务已启动，并检查 `application.yml` 中的连接地址是否正确。

### Q: 前端无法调用后端 API？
A:
1. 确保后端服务已启动
2. 检查 CORS 配置是否正确
3. 检查 `nuxt.config.ts` 中的 `apiBase` 配置

### Q: 如何修改默认管理员密码？
A: 登录后台后，可以通过数据库直接修改，或者后续实现密码修改功能。

### Q: 图片上传功能？
A: 当前版本文章封面支持 URL 形式，完整的图片上传功能可以后续集成 MinIO 或云存储实现。

---

## 后续计划

- [ ] 图片上传（集成 MinIO/OSS）
- [ ] RSS 订阅
- [ ] 文章目录 TOC
- [ ] 阅读进度条
- [ ] 站点统计
- [ ] 邮件通知
- [ ] 社交登录
- [ ] 多语言支持

---

## License

MIT License

---

## 联系方式

如有问题或建议，欢迎提交 Issue 或 PR。
