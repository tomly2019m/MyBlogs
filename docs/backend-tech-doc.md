# 后端技术文档

## 目录

1. [技术栈概览](#技术栈概览)
2. [项目结构](#项目结构)
3. [核心依赖详解](#核心依赖详解)
4. [架构设计](#架构设计)
5. [数据库设计](#数据库设计)
6. [Redis 缓存](#redis-缓存)
7. [安全认证](#安全认证)
8. [API 设计规范](#api-设计规范)
9. [配置说明](#配置说明)
10. [开发指南](#开发指南)
11. [部署说明](#部署说明)

---

## 技术栈概览

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | LTS 版本，支持新特性如 Records、Pattern Matching |
| Spring Boot | 3.2.1 | 主框架，提供自动配置和快速开发能力 |
| Spring Security | 6.x | 安全框架，处理认证和授权 |
| Spring Data MongoDB | 4.x | MongoDB 数据访问层 |
| Spring Data Redis | 3.x | Redis 数据访问和缓存支持 |
| MongoDB | 6.0 | NoSQL 文档数据库 |
| Redis | 7.x | 内存缓存数据库 |
| JWT (jjwt) | 0.12.3 | JSON Web Token 实现 |
| Lombok | 1.18.x | 减少样板代码 |
| MapStruct | 1.5.5 | 对象映射框架 |
| Maven | 3.9.x | 项目构建工具 |

---

## 项目结构

```
blog-backend/
├── src/
│   └── main/
│       ├── java/com/blog/
│       │   ├── BlogApplication.java      # 应用入口
│       │   ├── config/                   # 配置类
│       │   │   ├── CorsConfig.java       # 跨域配置
│       │   │   ├── SecurityConfig.java   # 安全配置
│       │   │   ├── MongoConfig.java      # MongoDB 配置
│       │   │   └── RedisConfig.java      # Redis 缓存配置
│       │   ├── controller/               # 控制器层
│       │   │   ├── ArticleController.java
│       │   │   ├── CategoryController.java
│       │   │   ├── TagController.java
│       │   │   ├── CommentController.java
│       │   │   └── admin/                # 管理端接口
│       │   │       ├── AdminArticleController.java
│       │   │       └── AuthController.java
│       │   ├── service/                  # 服务层
│       │   │   ├── ArticleService.java
│       │   │   └── impl/                 # 服务实现（含缓存注解）
│       │   │       └── ArticleServiceImpl.java
│       │   ├── repository/               # 数据访问层
│       │   │   ├── ArticleRepository.java
│       │   │   └── ...
│       │   ├── entity/                   # 实体类
│       │   │   ├── Article.java
│       │   │   ├── Category.java
│       │   │   ├── Tag.java
│       │   │   └── User.java
│       │   ├── dto/                      # 数据传输对象（请求）
│       │   │   ├── ArticleRequest.java
│       │   │   └── LoginRequest.java
│       │   ├── vo/                       # 视图对象（响应）
│       │   │   ├── ArticleVO.java
│       │   │   └── ApiResponse.java
│       │   ├── security/                 # 安全相关
│       │   │   ├── JwtUtils.java
│       │   │   └── JwtAuthenticationFilter.java
│       │   ├── exception/                # 异常处理
│       │   │   └── GlobalExceptionHandler.java
│       │   └── util/                     # 工具类
│       └── resources/
│           └── application.yml           # 应用配置
├── pom.xml                               # Maven 配置
└── Dockerfile                            # Docker 构建文件
```

---

## 核心依赖详解

### 1. Spring Boot Starter Web

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

**功能**：
- 内嵌 Tomcat 服务器
- Spring MVC 自动配置
- RESTful API 支持
- JSON 序列化/反序列化 (Jackson)

### 2. Spring Data MongoDB

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
```

**功能**：
- MongoDB 连接管理
- Repository 模式数据访问
- 自动索引创建
- 查询方法命名约定

**使用示例**：
```java
@Repository
public interface ArticleRepository extends MongoRepository<Article, String> {
    List<Article> findByStatus(String status);
    Page<Article> findByCategoryId(String categoryId, Pageable pageable);

    @Query("{ 'tags': { $in: ?0 } }")
    List<Article> findByTagsIn(List<String> tags);
}
```

### 3. Spring Security

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

**功能**：
- 认证和授权
- CSRF 防护
- Session 管理
- 密码加密 (BCrypt)

### 4. JWT (jjwt)

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
```

**功能**：
- Token 生成和验证
- 支持多种签名算法
- Claims 管理

**使用示例**：
```java
@Component
public class JwtUtils {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    public String generateToken(String username) {
        return Jwts.builder()
            .subject(username)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getSigningKey())
            .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}
```

### 5. Lombok

```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

**常用注解**：
- `@Data` - 生成 getter/setter/toString/equals/hashCode
- `@Builder` - 建造者模式
- `@NoArgsConstructor` / `@AllArgsConstructor` - 构造函数
- `@Slf4j` - 日志注入

### 6. MapStruct

```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
```

**功能**：
- 编译时对象映射
- 类型安全
- 高性能

**使用示例**：
```java
@Mapper(componentModel = "spring")
public interface ArticleMapper {
    ArticleVO toVO(Article article);
    Article toEntity(ArticleRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntity(ArticleRequest request, @MappingTarget Article article);
}
```

### 7. Spring Data Redis

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
```

**功能**：
- Redis 连接管理（Lettuce 客户端）
- 声明式缓存支持（@Cacheable、@CacheEvict）
- RedisTemplate 操作
- 连接池管理

**使用示例**：
```java
// 缓存查询结果
@Cacheable(value = "article", key = "#id")
public ArticleVO getArticleById(String id) {
    return articleRepository.findById(id)
        .map(this::toVO)
        .orElseThrow(() -> new BusinessException("文章不存在"));
}

// 清除缓存
@CacheEvict(value = "article", key = "#id")
public void updateArticle(String id, ArticleRequest request) {
    // 更新逻辑
}
```

---

## 架构设计

### 分层架构

```
┌─────────────────────────────────────────┐
│              Controller 层               │  ← 处理 HTTP 请求
├─────────────────────────────────────────┤
│               Service 层                 │  ← 业务逻辑
├─────────────────────────────────────────┤
│              Repository 层               │  ← 数据访问
├─────────────────────────────────────────┤
│               MongoDB                    │  ← 数据存储
└─────────────────────────────────────────┘
```

### 请求处理流程

```
HTTP Request
     │
     ▼
┌─────────────────┐
│  CORS Filter    │  ← 跨域处理
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  JWT Filter     │  ← Token 验证
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Controller     │  ← 参数验证、路由
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Service       │  ← 业务处理
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Repository     │  ← 数据操作
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   MongoDB       │
└─────────────────┘
```

### DTO/VO/Entity 设计

```
               请求                        响应
                │                          ▲
                ▼                          │
┌─────────────────────┐      ┌─────────────────────┐
│        DTO          │      │         VO          │
│  (Data Transfer     │      │   (View Object)     │
│   Object - 请求体)   │      │     响应体          │
└──────────┬──────────┘      └──────────▲──────────┘
           │                            │
           ▼                            │
┌─────────────────────────────────────────────────┐
│                   Entity                         │
│              (数据库文档模型)                     │
└─────────────────────────────────────────────────┘
```

---

## 数据库设计

### 文章集合 (articles)

```javascript
{
    "_id": ObjectId,
    "title": String,           // 文章标题
    "slug": String,            // URL 友好的标识
    "content": String,         // Markdown 内容
    "summary": String,         // 摘要
    "coverImage": String,      // 封面图片 URL
    "categoryId": String,      // 分类 ID
    "tags": [String],          // 标签列表
    "status": String,          // draft | published
    "viewCount": Number,       // 浏览量
    "likeCount": Number,       // 点赞数
    "createdAt": Date,         // 创建时间
    "updatedAt": Date,         // 更新时间
    "publishedAt": Date        // 发布时间
}
```

### 分类集合 (categories)

```javascript
{
    "_id": ObjectId,
    "name": String,            // 分类名称
    "slug": String,            // URL 标识
    "description": String,     // 描述
    "articleCount": Number,    // 文章数量
    "createdAt": Date
}
```

### 标签集合 (tags)

```javascript
{
    "_id": ObjectId,
    "name": String,            // 标签名称
    "slug": String,            // URL 标识
    "articleCount": Number,    // 文章数量
    "createdAt": Date
}
```

### 评论集合 (comments)

```javascript
{
    "_id": ObjectId,
    "articleId": String,       // 关联文章 ID
    "content": String,         // 评论内容
    "nickname": String,        // 昵称
    "email": String,           // 邮箱
    "website": String,         // 网站（可选）
    "parentId": String,        // 父评论 ID（回复）
    "status": String,          // pending | approved | spam
    "ipAddress": String,       // IP 地址
    "createdAt": Date
}
```

### 用户集合 (users)

```javascript
{
    "_id": ObjectId,
    "username": String,        // 用户名
    "password": String,        // 加密密码
    "email": String,           // 邮箱
    "role": String,            // admin | editor
    "createdAt": Date,
    "lastLoginAt": Date
}
```

### 索引设计

```java
@Document(collection = "articles")
@CompoundIndex(name = "status_created", def = "{'status': 1, 'createdAt': -1}")
public class Article {
    @Indexed
    private String slug;

    @Indexed
    private String categoryId;

    @Indexed
    private List<String> tags;
}
```

---

## Redis 缓存

### 概述

项目使用 Redis 作为缓存层，通过 Spring Cache 抽象实现声明式缓存，显著提升读取性能。

### 缓存架构

```
┌─────────────────────────────────────────────────────────────┐
│                        客户端请求                            │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                      Controller 层                           │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                    Service 层 (缓存注解)                      │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐      │
│  │ @Cacheable  │    │ @CacheEvict │    │  @Caching   │      │
│  │  查询缓存    │    │  清除缓存    │    │  组合操作    │      │
│  └──────┬──────┘    └──────┬──────┘    └──────┬──────┘      │
└─────────┼──────────────────┼──────────────────┼─────────────┘
          │                  │                  │
          ▼                  ▼                  ▼
┌─────────────────────────────────────────────────────────────┐
│                         Redis                                │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐     │
│  │ article  │  │article_  │  │ category │  │   tag    │     │
│  │   缓存    │  │  list    │  │   缓存    │  │   缓存   │     │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘     │
└─────────────────────────────────────────────────────────────┘
          │
          ▼ (缓存未命中)
┌─────────────────────────────────────────────────────────────┐
│                        MongoDB                               │
└─────────────────────────────────────────────────────────────┘
```

### 缓存配置

**RedisConfig.java**

```java
@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // JSON 序列化
        GenericJackson2JsonRedisSerializer jsonSerializer =
            new GenericJackson2JsonRedisSerializer(objectMapper());

        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(jsonSerializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(jsonSerializer);

        return template;
    }

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1))
            .serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(SerializationPair.fromSerializer(
                new GenericJackson2JsonRedisSerializer(objectMapper())))
            .disableCachingNullValues();

        // 不同缓存空间的过期时间
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        cacheConfigurations.put("article", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        cacheConfigurations.put("article_list", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigurations.put("category", defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigurations.put("tag", defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigurations.put("archive", defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigurations.put("dashboard", defaultConfig.entryTtl(Duration.ofMinutes(5)));

        return RedisCacheManager.builder(factory)
            .cacheDefaults(defaultConfig)
            .withInitialCacheConfigurations(cacheConfigurations)
            .build();
    }
}
```

### 缓存空间说明

| 缓存名称 | 过期时间 | 说明 |
|---------|---------|------|
| `article` | 30 分钟 | 文章详情缓存 |
| `article_list` | 10 分钟 | 文章列表缓存（分页） |
| `category` | 1 小时 | 分类数据缓存 |
| `tag` | 1 小时 | 标签数据缓存 |
| `archive` | 1 小时 | 文章归档缓存 |
| `dashboard` | 5 分钟 | 仪表盘统计缓存 |

### 缓存注解使用

#### 1. @Cacheable - 查询缓存

```java
// 根据 ID 缓存文章
@Cacheable(value = "article", key = "#id")
public ArticleVO getArticleById(String id) {
    return articleRepository.findById(id)
        .map(this::toVO)
        .orElseThrow(() -> new BusinessException("文章不存在"));
}

// 根据 slug 缓存文章
@Cacheable(value = "article", key = "'slug:' + #slug")
public ArticleVO getArticleBySlug(String slug) {
    // ...
}

// 缓存分页列表
@Cacheable(value = "article_list",
           key = "'published:' + #pageable.pageNumber + ':' + #pageable.pageSize")
public Page<ArticleVO> getPublishedArticles(Pageable pageable) {
    // ...
}

// 缓存所有标签
@Cacheable(value = "tag", key = "'all'")
public List<String> getAllTags() {
    // ...
}
```

#### 2. @CacheEvict - 清除缓存

```java
// 更新时清除单个缓存
@CacheEvict(value = "article", key = "#id")
public ArticleVO updateArticle(String id, ArticleRequest request) {
    // ...
}

// 清除整个缓存空间
@CacheEvict(value = "category", allEntries = true)
public Category createCategory(CategoryRequest request) {
    // ...
}
```

#### 3. @Caching - 组合操作

```java
// 创建文章时清除多个相关缓存
@Caching(evict = {
    @CacheEvict(value = "article_list", allEntries = true),
    @CacheEvict(value = "tag", allEntries = true),
    @CacheEvict(value = "archive", allEntries = true),
    @CacheEvict(value = "dashboard", allEntries = true)
})
public ArticleVO createArticle(ArticleRequest request) {
    // ...
}

// 更新文章时清除相关缓存
@Caching(evict = {
    @CacheEvict(value = "article", key = "#id"),
    @CacheEvict(value = "article_list", allEntries = true),
    @CacheEvict(value = "tag", allEntries = true),
    @CacheEvict(value = "archive", allEntries = true)
})
public ArticleVO updateArticle(String id, ArticleRequest request) {
    // ...
}
```

### 缓存策略总结

| Service 方法 | 缓存操作 | 缓存 Key |
|-------------|---------|----------|
| `getArticleById` | @Cacheable | `article::{id}` |
| `getArticleBySlug` | @Cacheable | `article::slug:{slug}` |
| `getPublishedArticles` | @Cacheable | `article_list::published:{page}:{size}` |
| `getArticlesByCategory` | @Cacheable | `article_list::category:{id}:{page}:{size}` |
| `getArticlesByTag` | @Cacheable | `article_list::tag:{tag}:{page}:{size}` |
| `getAllTags` | @Cacheable | `tag::all` |
| `getArchives` | @Cacheable | `archive::all` |
| `getAllCategories` | @Cacheable | `category::all` |
| `createArticle` | @CacheEvict | 清除列表、标签、归档缓存 |
| `updateArticle` | @CacheEvict | 清除文章详情及相关列表缓存 |
| `deleteArticle` | @CacheEvict | 清除文章详情及相关列表缓存 |

### 实体类序列化

缓存的对象需要支持序列化：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    // ...
}
```

### Redis 命令行调试

```bash
# 连接 Redis
redis-cli

# 查看所有缓存 key
KEYS *

# 查看特定缓存
KEYS article::*

# 获取缓存值
GET "article::slug:hello-world"

# 查看 TTL
TTL "article::slug:hello-world"

# 手动清除缓存
DEL "article::slug:hello-world"

# 清除所有缓存
FLUSHDB
```

---

## 安全认证

### JWT 认证流程

```
1. 登录请求
   POST /api/admin/auth/login
   Body: { "username": "admin", "password": "xxx" }
                    │
                    ▼
2. 验证凭证
   UserDetailsService.loadUserByUsername()
   PasswordEncoder.matches()
                    │
                    ▼
3. 生成 Token
   JwtUtils.generateToken()
                    │
                    ▼
4. 返回 Token
   Response: { "token": "eyJhbGc...", "expiresIn": 86400000 }
                    │
                    ▼
5. 后续请求携带 Token
   Header: Authorization: Bearer eyJhbGc...
                    │
                    ▼
6. Token 验证
   JwtAuthenticationFilter.doFilterInternal()
```

### Security 配置

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 公开接口
                .requestMatchers("/api/articles/**").permitAll()
                .requestMatchers("/api/categories/**").permitAll()
                .requestMatchers("/api/tags/**").permitAll()
                .requestMatchers("/api/comments/**").permitAll()
                .requestMatchers("/api/search/**").permitAll()
                .requestMatchers("/api/archives/**").permitAll()
                .requestMatchers("/api/admin/auth/login").permitAll()
                // 管理接口需要认证
                .requestMatchers("/api/admin/**").authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

---

## API 设计规范

### 统一响应格式

```java
@Data
@Builder
public class ApiResponse<T> {
    private int code;        // 状态码: 200=成功, 400=参数错误, 401=未认证, 500=服务器错误
    private String message;  // 消息
    private T data;          // 数据

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
            .code(200)
            .message("success")
            .data(data)
            .build();
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return ApiResponse.<T>builder()
            .code(code)
            .message(message)
            .build();
    }
}
```

### API 端点列表

#### 公开接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/articles` | 获取文章列表（分页） |
| GET | `/api/articles/{slug}` | 获取文章详情 |
| GET | `/api/categories` | 获取所有分类 |
| GET | `/api/categories/{slug}/articles` | 获取分类下的文章 |
| GET | `/api/tags` | 获取所有标签 |
| GET | `/api/tags/{slug}/articles` | 获取标签下的文章 |
| GET | `/api/comments/article/{articleId}` | 获取文章评论 |
| POST | `/api/comments` | 提交评论 |
| GET | `/api/search?keyword=xxx` | 搜索文章 |
| GET | `/api/archives` | 获取文章归档 |

#### 管理接口 (需要 JWT)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/admin/auth/login` | 管理员登录 |
| GET | `/api/admin/articles` | 获取所有文章（含草稿） |
| POST | `/api/admin/articles` | 创建文章 |
| PUT | `/api/admin/articles/{id}` | 更新文章 |
| DELETE | `/api/admin/articles/{id}` | 删除文章 |
| POST | `/api/admin/categories` | 创建分类 |
| PUT | `/api/admin/categories/{id}` | 更新分类 |
| DELETE | `/api/admin/categories/{id}` | 删除分类 |
| POST | `/api/admin/tags` | 创建标签 |
| DELETE | `/api/admin/tags/{id}` | 删除标签 |
| GET | `/api/admin/comments` | 获取所有评论 |
| PUT | `/api/admin/comments/{id}/approve` | 审核评论 |
| DELETE | `/api/admin/comments/{id}` | 删除评论 |
| POST | `/api/admin/upload` | 上传文件 |

### 分页参数

```
GET /api/articles?page=0&size=10&sort=createdAt,desc
```

响应格式：
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "content": [...],
        "totalElements": 100,
        "totalPages": 10,
        "size": 10,
        "number": 0,
        "first": true,
        "last": false
    }
}
```

---

## 配置说明

### application.yml

```yaml
server:
  port: 8090                          # 开发环境端口

spring:
  application:
    name: blog-backend

  data:
    mongodb:
      uri: mongodb://localhost:27017/blog
      auto-index-creation: true       # 自动创建索引
    redis:
      host: localhost
      port: 6379
      password:                       # 密码（如有）
      database: 0
      timeout: 3000ms
      lettuce:
        pool:
          max-active: 8               # 最大连接数
          max-idle: 8                 # 最大空闲连接
          min-idle: 0                 # 最小空闲连接
          max-wait: -1ms              # 获取连接最大等待时间

  cache:
    type: redis
    redis:
      time-to-live: 3600000           # 默认缓存过期时间：1小时
      cache-null-values: false        # 不缓存空值

  servlet:
    multipart:
      max-file-size: 10MB             # 最大文件大小
      max-request-size: 10MB          # 最大请求大小

jwt:
  secret: your-256-bit-secret-key     # JWT 密钥（生产环境需更换）
  expiration: 86400000                # Token 有效期（24小时）

logging:
  level:
    root: INFO
    com.blog: DEBUG                   # 项目日志级别
    org.springframework.data.mongodb: DEBUG
```

### 环境变量（生产环境）

```bash
# MongoDB
SPRING_DATA_MONGODB_URI=mongodb://user:pass@host:27017/blog

# Redis
SPRING_DATA_REDIS_HOST=redis-host
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_PASSWORD=your-redis-password

# JWT
JWT_SECRET=your-production-secret-key-change-this

# Server
SERVER_PORT=8080
```

---

## 开发指南

### 环境准备

1. **安装 JDK 17**
   ```bash
   # Ubuntu
   sudo apt install openjdk-17-jdk

   # 验证
   java -version
   ```

2. **安装 MongoDB 6.0**
   ```bash
   # Docker 方式
   docker run -d --name mongodb -p 27017:27017 mongo:6.0
   ```

3. **安装 Redis 7.x**
   ```bash
   # Docker 方式
   docker run -d --name redis -p 6379:6379 redis:7-alpine

   # 验证连接
   docker exec -it redis redis-cli ping
   # 应返回 PONG
   ```

4. **安装 Maven**
   ```bash
   sudo apt install maven
   ```

### 本地运行

```bash
cd blog-backend

# 确保 MongoDB 和 Redis 已启动
docker start mongodb redis

# 安装依赖
./mvnw clean install -DskipTests

# 运行
./mvnw spring-boot:run

# 或者指定配置文件
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### 代码规范

1. **包命名**：全小写，`com.blog.module`
2. **类命名**：大驼峰，如 `ArticleService`
3. **方法命名**：小驼峰，如 `findBySlug`
4. **常量命名**：全大写下划线，如 `MAX_PAGE_SIZE`

### 添加新功能流程

1. **创建 Entity**
   ```java
   @Document(collection = "examples")
   @Data
   public class Example {
       @Id
       private String id;
       private String name;
       private LocalDateTime createdAt;
   }
   ```

2. **创建 Repository**
   ```java
   @Repository
   public interface ExampleRepository extends MongoRepository<Example, String> {
       Optional<Example> findByName(String name);
   }
   ```

3. **创建 Service**
   ```java
   public interface ExampleService {
       List<Example> findAll();
       Example create(ExampleRequest request);
   }

   @Service
   @RequiredArgsConstructor
   public class ExampleServiceImpl implements ExampleService {
       private final ExampleRepository repository;
       // 实现方法...
   }
   ```

4. **创建 Controller**
   ```java
   @RestController
   @RequestMapping("/api/examples")
   @RequiredArgsConstructor
   public class ExampleController {
       private final ExampleService service;

       @GetMapping
       public ApiResponse<List<Example>> list() {
           return ApiResponse.success(service.findAll());
       }
   }
   ```

---

## 部署说明

### Docker 部署

**Dockerfile**
```dockerfile
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/blog-backend-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

**构建镜像**
```bash
# 先打包
./mvnw package -DskipTests

# 构建镜像
docker build -t blog-backend:latest .

# 运行
docker run -d \
  --name blog-backend \
  -p 8080:8080 \
  -e SPRING_DATA_MONGODB_URI=mongodb://host:27017/blog \
  -e JWT_SECRET=your-secret \
  blog-backend:latest
```

### Docker Compose 部署

```bash
# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f backend

# 停止服务
docker-compose down
```

### 生产环境检查清单

- [ ] 更换 JWT 密钥
- [ ] 配置 MongoDB 认证
- [ ] 配置 Redis 密码
- [ ] 启用 HTTPS
- [ ] 配置日志收集
- [ ] 设置健康检查端点
- [ ] 配置限流
- [ ] 启用 GZIP 压缩
- [ ] 配置 Redis 持久化

---

## 常见问题

### 1. MongoDB 连接失败

```
检查：
1. MongoDB 服务是否运行
2. 连接 URI 是否正确
3. 网络是否可达
4. 认证信息是否正确
```

### 2. Redis 连接失败

```
检查：
1. Redis 服务是否运行: docker ps | grep redis
2. 端口是否正确（默认 6379）
3. 密码是否正确
4. 防火墙是否开放端口

测试连接：
redis-cli -h localhost -p 6379 ping
```

### 3. 缓存不生效

```
检查：
1. @EnableCaching 注解是否添加
2. 方法是否是 public
3. 同类内部调用不会触发缓存（AOP 代理限制）
4. 检查 Redis 中是否有对应 key：KEYS *
```

### 4. JWT Token 无效

```
检查：
1. Token 是否过期
2. 密钥是否一致
3. Token 格式是否正确（Bearer 前缀）
```

### 5. CORS 跨域问题

```java
// 确保 CorsConfig 配置正确
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOriginPatterns("*")
            .allowedMethods("*")
            .allowedHeaders("*")
            .allowCredentials(true);
    }
}
```

---

## 参考资料

- [Spring Boot 官方文档](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data MongoDB 文档](https://docs.spring.io/spring-data/mongodb/docs/current/reference/html/)
- [Spring Data Redis 文档](https://docs.spring.io/spring-data/redis/docs/current/reference/html/)
- [Spring Cache 文档](https://docs.spring.io/spring-framework/docs/current/reference/html/integration.html#cache)
- [Spring Security 文档](https://docs.spring.io/spring-security/reference/)
- [jjwt GitHub](https://github.com/jwtk/jjwt)
- [MapStruct 文档](https://mapstruct.org/documentation/stable/reference/html/)
- [Redis 官方文档](https://redis.io/docs/)
