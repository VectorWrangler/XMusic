# XMusic Server 🎵

> 基于 Spring Boot 4 + Kotlin 的高性能音乐服务端

![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0-6DB33F?logo=springboot)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis_Plus-3.5-blue)

---

## 简介

**XMusic Server** 是 XMusic 桌面音乐播放器的后端服务，提供用户认证、歌曲管理、歌单系统、最近播放、搜索、文件上传等完整的 REST API。采用 Spring Boot 4 + Kotlin/Java 双语言开发，PostgreSQL 持久化 + Redis 缓存 + S3 兼容对象存储。

核心设计理念：

- **Controller / DTO / VO 全面 Kotlin 化**：消除 Java Lombok → Kotlin 的编译期兼容问题，`data class` 直接编译字节码
- **Service 层纯 Java**：稳定可靠的业务逻辑层，渐进式迁移
- **JWT 双令牌认证**：Access Token（15 分钟）+ Refresh Token（7 天），支持无感刷新
- **多级缓存策略**：Spring Cache + Redis，歌单详情 / 歌曲列表 / 艺人信息分级缓存
- **限流防护**：基于 AOP 的 `@RateLimit` 注解，Redis 计数器 + 滑动窗口

---

## 功能特性

### 🔐 用户认证

- 邮箱 + 验证码注册（Thymeleaf 邮件模板）
- 统一登录：密码或验证码二选一
- JWT 双令牌机制，支持 Refresh Token 轮换
- Spring Security + `JwtAuthenticationFilter` 无状态鉴权
- 角色权限：`ROLE_USER` / `ROLE_ADMIN`，管理接口需 ADMIN 角色

### 🎵 歌曲管理

- 歌曲 CRUD（管理后台）
- 预签名 URL 播放（S3 兼容存储）
- 歌词存储与查询（LRC / YRC / TXT 格式，支持原文 + 翻译）
- 播放次数统计
- 艺人 / 专辑关联管理

### 📋 歌单系统

- 创建 / 查看普通歌单
- 批量添加 / 移除歌曲
- 隐私控制：公开 / 仅自己 / 仅粉丝
- 喜欢歌单（自动创建 `FAVORITE` 类型歌单）
- 最近播放歌单（自动创建 `RECENT` 类型歌单）
- 歌单封面自动更新（取第一首歌曲封面 + 水印）

### 🕐 最近播放

- 上报播放记录（含时长、来源）
- 分页查询播放历史
- 播放进度同步与查询
- 单条 / 批量 / 清空删除
- 上报接口限流：3 次/秒

### 🔍 搜索

- 歌曲模糊搜索（歌名 + 歌词关键词）
- 分页结果

### 📁 文件上传

- S3 预签名上传 URL 生成
- 支持 `audio` / `lyric` / `cover` 三种类型
- 文件存在性验证
- 多尺寸封面自动生成（128 / 256 / 512 / 1024）
- 图片水印叠加（爱心图标，用于喜欢歌单封面）

### 🛡 安全与限流

- `@RateLimit` 自定义注解，支持按用户 / IP 限流
- 验证码发送频率控制（60 秒间隔 + 每日上限）
- 登录失败次数限制（连续 5 次锁定 15 分钟）
- 全局异常处理 + 统一响应格式 `Result<T>`

---

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **语言** | Java + Kotlin | 21 / 2.3.21 |
| **框架** | Spring Boot | 4.0.3 |
| **安全** | Spring Security + JJWT | 0.12.6 |
| **数据库** | PostgreSQL + MyBatis-Plus | 17 / 3.5.15 |
| **缓存** | Spring Cache + Redis (Lettuce) | 7 |
| **对象存储** | AWS S3 SDK (MinIO 兼容) | 2.42.17 |
| **邮件** | Spring Mail + Thymeleaf | — |
| **API 文档** | SpringDoc OpenAPI (Swagger) | 2.8.8 |
| **对象映射** | MapStruct | 1.5.5 |
| **图片处理** | Thumbnailator + webp-imageio | 0.4.21 |
| **AOP** | Spring AspectJ | — |

---

## 项目结构

```
src/main/java/com/imly/xmusic/server/
├── XMusicServerApplication.kt       # 启动入口
├── controller/                      # REST 控制器 (Kotlin)
│   ├── AuthController.kt            # 认证：注册/登录/刷新令牌
│   ├── SongController.kt            # 歌曲：播放URL/歌词
│   ├── PlaylistController.kt        # 歌单：CRUD + 权限校验
│   ├── LikeController.kt            # 喜欢：收藏/取消/查询
│   ├── RecentPlayController.kt      # 最近播放：记录/进度/限流
│   ├── SearchController.kt          # 搜索：歌曲模糊搜索
│   ├── UserController.kt            # 用户：我的歌单
│   └── admin/                       # 管理后台控制器
│       ├── AdminAuthController.kt   # 管理员登录
│       ├── SongAdminController.kt   # 歌曲管理 CRUD
│       ├── UserAdminController.kt   # 用户管理
│       ├── RoleAdminController.kt   # 角色管理
│       └── UploadController.kt      # 文件上传
├── dto/                             # 请求 DTO (Kotlin data class)
│   ├── LoginDTO.kt                  # 登录请求
│   ├── RegisterByMailDTO.kt         # 注册请求
│   ├── RecordPlayDTO.kt             # 播放上报
│   ├── PageDTO.kt                   # 分页基类
│   ├── playlist/                    # 歌单相关 DTO
│   └── admin/                       # 管理后台 DTO
├── vo/                              # 响应 VO (Kotlin data class)
│   ├── SongVO.kt                    # 歌曲视图
│   ├── PlaylistDetailVO.kt          # 歌单详情
│   ├── RecentPlayItemVO.kt          # 播放记录项
│   ├── ImageSizeVO.kt               # 多尺寸图片
│   ├── auth/                        # 认证相关 VO
│   ├── admin/                       # 管理后台 VO
│   └── playlist/                    # 歌单 VO
├── entity/                          # 数据库实体 (Java + Lombok)
│   ├── User.java                    # 用户
│   ├── Song.java                    # 歌曲
│   ├── Album.java                   # 专辑
│   ├── Artist.java                  # 艺人
│   ├── Playlist.java                # 歌单
│   ├── PlaylistSong.java            # 歌单-歌曲关联
│   └── ...
├── service/                         # 业务接口
│   ├── AuthService.java             # 认证服务
│   ├── SongService.java             # 歌曲服务
│   ├── PlaylistService.java         # 歌单服务
│   ├── LikeService.java             # 喜欢服务
│   ├── RecentPlayService.java       # 最近播放服务
│   ├── SearchService.java           # 搜索服务
│   ├── ImageService.java            # 图片处理（水印/多尺寸）
│   ├── UploadService.java           # 文件上传
│   └── impl/                        # 业务实现 (Java)
├── mapper/                          # MyBatis-Plus Mapper
├── common/                          # 公共模块
│   ├── config/                      # Spring 配置
│   │   ├── SecurityConfig.java      # 安全配置
│   │   ├── S3Config.java            # S3 客户端配置
│   │   ├── RedisCacheConfig.java    # 缓存配置
│   │   └── ...
│   ├── enums/                       # 枚举
│   │   ├── ErrorCode.java           # 统一错误码
│   │   └── ...
│   ├── exception/                   # 全局异常处理
│   ├── filter/                      # JWT 过滤器
│   ├── result/                      # 统一响应 Result<T>
│   └── utils/                       # 工具类 (JWT/S3)
└── converter/                       # MapStruct 对象转换器
```

---

## API 概览

### 认证接口 `POST /auth/**`

| 端点 | 说明 |
|------|------|
| `POST /auth/code` | 发送邮箱验证码 |
| `POST /auth/register` | 邮箱注册 |
| `POST /auth/login` | 统一登录（密码或验证码） |
| `POST /auth/refresh` | 刷新 Access Token |
| `GET /auth/userinfo` | 获取当前用户信息 |

### 歌曲接口 `GET /songs/**`

| 端点 | 说明 |
|------|------|
| `GET /songs/{id}/url` | 获取预签名播放 URL |
| `GET /songs/{id}/lyric` | 获取歌词（原文 + 翻译） |

### 歌单接口 `/playlist/**`

| 端点 | 说明 |
|------|------|
| `POST /playlist/add` | 创建歌单 |
| `GET /playlist?id=` | 查看歌单详情 |
| `POST /playlist/{id}/songs` | 批量添加歌曲（需所有者/管理员） |
| `DELETE /playlist/{id}/songs` | 批量移除歌曲（需所有者/管理员） |

### 喜欢接口 `/like/**`

| 端点 | 说明 |
|------|------|
| `POST /like/{songId}` | 喜欢歌曲 |
| `POST /like/{songId}/cancel` | 取消喜欢 |
| `GET /like/{songId}/status` | 查询喜欢状态 |
| `GET /like/detail` | 喜欢歌单详情 |
| `GET /like/songs` | 喜欢歌曲列表（分页） |
| `GET /like/songs/ids` | 喜欢歌曲 ID 列表 |

### 最近播放 `/recent-play/**`

| 端点 | 说明 |
|------|------|
| `POST /recent-play/record` | 上报播放记录 |
| `GET /recent-play/list` | 播放历史（分页） |
| `DELETE /recent-play/song/{songId}` | 移除单条记录 |
| `POST /recent-play/batch-remove` | 批量移除 |
| `DELETE /recent-play/clear` | 清空全部 |
| `POST /recent-play/progress` | 同步播放进度 |
| `GET /recent-play/progress` | 查询播放进度 |

### 搜索 `GET /search/songs`

| 端点 | 说明 |
|------|------|
| `GET /search/songs` | 按关键词搜索歌曲 |

### 管理后台 `/admin/**`（需 ADMIN 角色）

| 端点 | 说明 |
|------|------|
| `POST /admin/auth/login` | 管理员登录 |
| `GET /admin/auth/userinfo` | 管理员信息 |
| `POST /admin/songs` | 创建歌曲 |
| `GET /admin/songs` | 歌曲分页查询 |
| `GET /admin/songs/{id}` | 歌曲详情 |
| `PUT /admin/songs/{id}` | 更新歌曲 |
| `DELETE /admin/songs/{id}` | 删除歌曲 |
| `DELETE /admin/songs/batch` | 批量删除歌曲 |
| `GET /admin/users` | 用户分页查询 |
| `DELETE /admin/users/{id}` | 删除用户 |
| `DELETE /admin/users/batch` | 批量删除用户 |
| `GET /admin/roles` | 获取所有角色 |
| `POST /admin/upload/{type}` | 获取上传预签名 URL |
| `POST /admin/upload/verify` | 验证文件上传状态 |

---

## 统一响应格式

所有接口返回 `Result<T>` 结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

错误响应：

```json
{
  "code": 1003,
  "message": "权限不足，无法操作",
  "data": null
}
```

错误码体系 [ErrorCode.java](src/main/java/com/imly/xmusic/server/common/enums/ErrorCode.java)：
- `5xx` 系统异常
- `10xx` 业务异常（参数、权限、资源等）
- `20xx` 用户模块
- `30xx` 歌曲模块
- `40xx` 歌单模块
- `50xx` 评论模块
- `60xx` 最近播放模块

---

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.8+
- PostgreSQL 17+
- Redis 7+
- S3 兼容存储（MinIO / AWS S3）

### 配置

在 `src/main/resources/` 下创建 `application.yml` 或在环境中配置：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/xmusic
    username: xmusic
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
  mail:
    host: smtp.example.com
    port: 587
    username: noreply@example.com
    password: your_mail_password

app:
  s3:
    endpoint: http://localhost:9000
    access-key: minioadmin
    secret-key: minioadmin
    bucket: xmusic
  jwt:
    secret: your-jwt-secret-key-at-least-256-bits
  cors:
    allowed-origins: http://localhost:1420
```

### 运行

```bash
# 编译
mvnw clean compile

# 启动（开发模式）
mvnw spring-boot:run

# 打包
mvnw clean package -DskipTests

# 运行 jar
java -jar target/XMusicServer-0.0.1-SNAPSHOT.jar
```

启动后访问：
- API 服务：`http://localhost:8080`
- Swagger 文档：`http://localhost:8080/swagger-ui/index.html`

---

## 相关链接

- [XMusic 前端](https://github.com/VectorWrangler/XMusic) — Tauri v2 + Vue 3 桌面客户端
- [Spring Boot 4 文档](https://docs.spring.io/spring-boot/)
- [MyBatis-Plus 文档](https://baomidou.com/)
- [MinIO](https://min.io/) — S3 兼容对象存储

---

## 许可证

[MIT](LICENSE)
