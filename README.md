# XMusic 🎵

> 全栈音乐播放器平台 — 桌面客户端 + 管理后台 + 服务端，Monorepo 统一管理

[![Tauri](https://img.shields.io/badge/Tauri-2.x-FFC131?logo=tauri)](https://v2.tauri.app/)
[![Vue](https://img.shields.io/badge/Vue-3-4FC08D?logo=vue.js)](https://vuejs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript)](https://www.typescriptlang.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Rust](https://img.shields.io/badge/Rust-2021-000000?logo=rust)](https://www.rust-lang.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis)](https://redis.io/)
[![Python](https://img.shields.io/badge/Python-3.12-3776AB?logo=python)](https://www.python.org/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.1-009688?logo=fastapi)](https://fastapi.tiangolo.com/)

---

## 简介

**XMusic** 是一个全栈音乐播放器平台，包含四个子项目：

| 模块 | 说明 | 技术栈 |
|------|------|--------|
| **Tauri-PC** | 桌面音乐播放器客户端 | Tauri v2 + Vue 3 + TypeScript + Rust |
| **Admin-Web** | Web 管理后台 | Vue 3 + Vite + Naive UI + UnoCSS |
| **Backend** | REST API 服务端 | Spring Boot 4 + Kotlin/Java + PostgreSQL + Redis |
| **Embedding Service** | 音频特征向量微服务 | Python 3.12 + FastAPI + librosa + pgvector |

### 核心亮点

- 🎧 **桌面音乐播放器** — 基于 Web Audio API 的自研音频引擎，支持本地 + 在线双模播放
- 🎨 **Apple Music 风格歌词** — 集成 AMLL 渲染引擎（PixiJS），支持逐行动画、桌面悬浮窗
- 🤖 **AI 音乐助手** — 内置"小乐"聊天助手，支持 Markdown 渲染、浮动面板交互
- 🖥️ **跨平台系统媒体集成** — Windows SMTC / macOS MPNowPlayingInfoCenter / Linux MPRIS
- 🎨 **MD3 主题系统** — Material Design 3 色彩方案，明暗模式、封面跟随着色
- 🔐 **完整用户体系** — JWT 双令牌认证、邮箱验证码注册、角色权限管理
- 📋 **歌单 & 收藏** — 创建/分享歌单、喜欢歌曲、最近播放、播放历史
- 🔍 **多维度搜索** — 在线 API 搜索 + 本地 Fuse.js 模糊搜索
- 🎯 **相似歌曲推荐** — 基于 pgvector 音频特征向量余弦相似度，智能推荐听感相似的歌曲
- 🛡 **安全防护** — 限流、登录锁定、全局异常处理、统一响应格式

---

## 目录结构

```
XMusic/
├── Tauri-PC/                  # 桌面客户端 (Tauri v2 + Vue 3)
│   ├── src/                   #   Vue 前端源码
│   │   ├── components/        #     组件（播放器/歌词/AI聊天/布局/列表/搜索）
│   │   ├── views/             #     页面视图（首页/搜索/历史/喜欢/本地/主题/聊天）
│   │   ├── stores/            #     Pinia 状态管理（播放/歌词/主题/认证/设置）
│   │   ├── service/           #     核心服务层（音频引擎/API/资源管理）
│   │   ├── composables/       #     组合式函数（聊天/歌词同步/媒体控制）
│   │   ├── router/            #     Vue Router 路由
│   │   └── utils/             #     工具函数
│   ├── src-tauri/             #   Tauri Rust 后端
│   │   └── src/
│   │       ├── commands/      #     IPC 命令（窗口/播放状态/本地音乐/媒体控制）
│   │       ├── services/      #     服务层（本地音乐扫描/系统媒体集成）
│   │       ├── tray/          #     系统托盘
│   │       └── windows/       #     多窗口管理
│   ├── windows/               #   独立子窗口前端
│   │   ├── desktop_lyric/     #     桌面歌词悬浮窗
│   │   └── shared/            #     子窗口共享模块
│   └── package.json
│
├── Admin-Web/                 # Web 管理后台 (Vue 3 + Naive UI)
│   ├── src/
│   │   ├── views/             #     管理页面
│   │   ├── components/        #     通用组件
│   │   ├── store/             #     Pinia 状态管理
│   │   ├── service/           #     API 服务层
│   │   ├── router/            #     路由（支持静态/动态权限路由）
│   │   └── locales/           #     国际化（i18n）
│   ├── packages/              #   内部包（axios/hooks/utils/color/materials/uno-preset）
│   └── package.json
│
├── Backend/                   # REST API 服务端 (Spring Boot 4 + Kotlin)
│   ├── src/main/java/com/imly/xmusic/server/
│   │   ├── controller/        #     REST 控制器 (Kotlin)
│   │   ├── service/           #     业务逻辑层 (Java)
│   │   ├── entity/            #     数据库实体 (Java + Lombok)
│   │   ├── dto/               #     请求 DTO (Kotlin data class)
│   │   ├── vo/                #     响应 VO (Kotlin data class)
│   │   ├── mapper/            #     MyBatis-Plus Mapper
│   │   ├── common/            #     公共模块（配置/过滤器/异常/工具）
│   │   └── converter/         #     MapStruct 对象转换器
│   ├── init.sql               #   数据库初始化脚本（含触发器/存储过程）
│   └── pom.xml
│
├── Embedding-Service/         # 音频特征向量微服务 (Python + FastAPI)
│   ├── app/
│   │   ├── main.py            #     FastAPI 应用入口
│   │   ├── api/routes/        #     REST 端点 (health / embedding)
│   │   ├── core/config.py     #     环境变量配置
│   │   ├── models/schemas.py  #     Pydantic 模型
│   │   └── services/          #     服务层 (db / s3 / audio / worker)
│   ├── scripts/               #     CLI 工具 (批量向量生成)
│   ├── Dockerfile
│   └── pyproject.toml
│
├── pom.xml                    # Maven 父 POM（聚合 Backend 模块）
└── README.md
```

---

## 技术架构总览

```
┌─────────────────────────────────────────────────────────┐
│                      用户端                              │
│  ┌──────────────────┐  ┌──────────────────────────────┐ │
│  │   Tauri-PC        │  │   Admin-Web                  │ │
│  │   桌面客户端       │  │   Web 管理后台                │ │
│  │   (Tauri+Vue3)    │  │   (Vue3+NaiveUI)             │ │
│  └────────┬─────────┘  └──────────────┬───────────────┘ │
│           │          HTTP/REST         │                 │
│           └──────────────┬─────────────┘                 │
└──────────────────────────┼──────────────────────────────┘
                           │
              ┌────────────┴────────────┐
              │       Backend           │
              │   Spring Boot 4         │
              │   Kotlin/Java           │
              │   ┌──────────────────┐  │
              │   │  Spring Security │  │
              │   │  JWT 双令牌认证   │  │
              │   │  @RateLimit 限流  │  │
              │   └──────────────────┘  │
              └──────┬────────┬─────────┘
                     │        │
              ┌──────┴──┐ ┌──┴────────┐
              │PostgreSQL│ │ Redis     │
              │  17      │ │ Cache     │
              └──────────┘ └───────────┘
                     │
              ┌──────┴──────────┐
              │  S3 (MinIO)     │
              │  对象存储        │
              └─────────────────┘
```

---

## 快速开始

### 环境要求

| 工具 | 最低版本 | 说明 |
|------|---------|------|
| **Node.js** | ≥ 20.19.0 | 前端运行时 |
| **pnpm** | ≥ 10.5.0 | 前端包管理器 |
| **Rust** | latest stable | Tauri 桌面壳层编译 |
| **JDK** | 21 | 后端编译与运行 |
| **Maven** | 3.8+ | 后端构建工具 |
| **PostgreSQL** | 17 | 主数据库 |
| **Redis** | 7 | 缓存与限流 |
| **MinIO** (或 AWS S3) | — | 对象存储（音频/歌词/封面） |

### 1. 克隆项目

```bash
git clone https://github.com/VectorWrangler/XMusic.git
cd XMusic
```

### 2. 启动后端

```bash
cd Backend

# 1. 创建数据库并执行初始化脚本
psql -U postgres -c "CREATE DATABASE xmusic;"
psql -U postgres -d xmusic -f init.sql

# 2. 配置 application.yml（数据库/Redis/S3/邮件/JWT）
#    参考 Backend/README.md 中的配置说明

# 3. 启动服务
./mvnw spring-boot:run
```

后端默认运行在 `http://localhost:8080`，Swagger 文档位于 `http://localhost:8080/swagger-ui/index.html`。

### 3. 启动桌面客户端

```bash
cd Tauri-PC

# 安装依赖
pnpm install

# 启动 Tauri 开发模式（桌面应用 + 热更新）
pnpm dev

# 或仅启动 Web 模式（浏览器预览）
pnpm dev:web
```

桌面客户端开发服务器默认运行在 `http://localhost:1420`。

### 4. 启动管理后台

```bash
cd Admin-Web

# 安装依赖
pnpm install

# 启动开发服务器
pnpm dev
```

管理后台默认运行在 `http://localhost:9527`。

### 5. 使用 Docker Compose（一键启动全部服务）

如果已安装 Docker，可以用 Compose 一键启动 PostgreSQL、Redis、RustFS（S3）、Backend 和 Admin-Web，无需手动安装数据库和对象存储。

```bash
# 1. 启动全部服务（首次会构建 Backend 和 Admin-Web 镜像，耗时较长）
docker compose --env-file .env.docker up -d --build

# 2. 查看各服务状态
docker compose ps

# 3. 查看 Backend 日志（等待启动完成）
docker compose logs -f backend
```

启动后各服务访问地址：

| 服务 | 地址 | 说明 |
| --- | --- | --- |
| Backend API | `http://localhost:8080` | REST API + Swagger (`/swagger-ui`) |
| Admin-Web | `http://localhost:9527` | 管理后台（Nginx 静态托管） |
| PostgreSQL | `localhost:5532` | 数据库（已自动执行 `init.sql` 建表） |
| Redis | `localhost:6379` | 缓存 |
| RustFS API | `http://localhost:9000` | S3 兼容对象存储 |
| RustFS Console | `http://localhost:9001` | RustFS 管理控制台 |
| Embedding Service | `http://localhost:8000` | 音频特征向量生成 (`/health`) |

**首次启动后需要配置 RustFS**：进入控制台 `http://localhost:9001`，用管理员账号（`admin` / `123456`）登录，创建一对 Access Key（`xmusic` / `xmusic_123`），然后更新 `.env.docker` 中的 `S3_ACCESS_KEY` 和 `S3_SECRET_KEY` 并重启 Backend：

```bash
docker compose --env-file .env.docker up -d --build backend
```

**常用命令**：

```bash
# 仅重建 Backend（代码改动后）
docker compose --env-file .env.docker up -d --build backend

# 仅重建 Admin-Web
docker compose --env-file .env.docker up -d --build admin-web

# 停止全部服务
docker compose down

# 停止并清除所有数据（数据库、缓存、文件）
docker compose down -v
```

**Tauri-PC 桌面客户端**不在 Compose 中运行（Tauri 原生层需要系统 WebView 和 Rust 编译），仍在宿主机启动：

```bash
cd Tauri-PC
pnpm install
pnpm dev
```

Tauri-PC 的 Vite dev server 已配置 `/api` 代理到 `http://localhost:8080`，可直接连接 Compose 中的 Backend。

---

## 子项目详情

### Tauri-PC — 桌面音乐播放器

面向终端用户的跨平台桌面应用，融合 AI 聊天、Apple Music 风格歌词、Material Design 3 主题。

**主要功能：**
- 基于 Web Audio API 的自研音频引擎（播放/暂停/进度/倍速/频谱分析）
- Apple Music 风格歌词渲染（LRC/YRC 解析、逐行动画、桌面悬浮窗）
- MD3 色彩系统（明暗模式、自定义强调色、封面跟随着色、背景图片/视频）
- AI 音乐助手"小乐"（浮动面板 + 独立页面、Markdown 渲染）
- 跨平台系统媒体控制（Windows SMTC / macOS MPNowPlayingInfoCenter / Linux MPRIS）
- 本地音乐扫描与管理（Rust 后端 walkdir + lofty 元数据提取）
- 用户系统（注册/登录/Token 持久化/收藏同步）
- 多窗口架构（主窗口 + 桌面歌词悬浮窗 + 状态同步测试窗口）

详见 [Tauri-PC/README.md](Tauri-PC/README.md)

### Admin-Web — Web 管理后台

面向管理员的 Web 后台管理系统，管理歌曲、用户、角色等资源。

**主要功能：**
- 基于 SoybeanAdmin 的现代化管理模板
- 静态/动态权限路由、角色权限控制
- 歌曲管理（CRUD、批量操作、文件上传）
- 用户管理（查询、封禁、删除）
- 国际化支持（中/英）
- 丰富的主题配置（与 UnoCSS 深度集成）
- 命令行工具（git 提交规范、自动路由生成）

详见 [Admin-Web/README.md](Admin-Web/README.md)

### Backend — REST API 服务端

为桌面客户端和管理后台提供统一的 REST API。

**主要功能：**
- JWT 双令牌认证（Access Token 15 分钟 + Refresh Token 7 天）
- 邮箱验证码注册（Thymeleaf 邮件模板）
- 歌曲管理（CRUD、预签名 URL 播放、歌词存储、播放统计）
- 歌单系统（创建/分享/隐私控制/封面自动生成）
- 喜欢 & 收藏（自动创建 FAVORITE 歌单）
- 最近播放（记录上报/进度同步/限流保护）
- 搜索（歌曲模糊搜索、歌词全文检索）
- 文件上传（S3 预签名上传、多尺寸封面、图片水印）
- 安全防护（限流注解、登录锁定、全局异常处理）

详见 [Backend/README.md](Backend/README.md)

### Embedding Service — 音频特征向量微服务

为相似歌曲推荐提供音频特征向量生成能力，Backend 在向量缺失时异步触发，同时 fallback 到随机推荐保证用户体验。

**主要功能：**
- `POST /api/embedding/generate` — 按歌曲 ID 生成 65 维音频特征向量（librosa MFCC+Chroma+BPM）
- `GET /health` — 健康检查
- CLI 批量模式 — `scripts/batch_embed.py` 可为全库歌曲生成向量
- 向量写入 pgvector 的 `song_embedding` 表，供 Backend 余弦相似度查询

详见 [Embedding-Service/README.md](Embedding-Service/README.md)

---

## 技术栈详情

### 前端（Tauri-PC）

| 技术 | 用途 |
|------|------|
| Vue 3 (Composition API) | UI 框架 |
| TypeScript 5 | 类型安全 |
| Vite 6 | 构建工具 |
| Pinia | 状态管理（持久化插件） |
| Vue Router | 路由 |
| Naive UI | 组件库 |
| PixiJS 7 | WebGL 渲染（歌词背景） |
| AMLL (core + lyric + pixi) | Apple Music 风格歌词 |
| Axios | HTTP 请求 |
| markdown-it | Markdown 渲染（AI 聊天） |
| Fuse.js | 本地模糊搜索 |
| LocalForage | IndexedDB 离线存储 |
| VueUse | Composition API 工具集 |
| Day.js | 时间处理 |
| Sass | CSS 预处理 |

### 前端（Admin-Web）

| 技术 | 用途 |
|------|------|
| Vue 3 | UI 框架 |
| Vite 8 | 构建工具 |
| TypeScript | 类型安全 |
| Naive UI | 组件库 |
| UnoCSS | 原子化 CSS |
| Pinia | 状态管理 |
| Vue Router + Elegant Router | 自动化文件路由 |
| Vue I18n | 国际化 |
| ECharts | 图表 |
| Axios | HTTP 请求 |

### 后端（Backend）

| 技术 | 版本 | 用途 |
|------|------|------|
| Java + Kotlin | 21 / 2.3.21 | 编程语言 |
| Spring Boot | 4.0.3 | 应用框架 |
| Spring Security + JJWT | 0.12.6 | 认证鉴权 |
| MyBatis-Plus | 3.5.15 | ORM |
| PostgreSQL | 17 | 关系数据库 |
| Redis (Lettuce) | 7 | 缓存与限流 |
| AWS S3 SDK | 2.42.17 | 对象存储（MinIO 兼容） |
| SpringDoc OpenAPI | 2.8.8 | API 文档（Swagger） |
| MapStruct | 1.5.5 | 对象映射 |
| Thumbnailator | 0.4.21 | 图片处理 |
| Spring AI | 2.0.0-M4 | AI 集成 |

### 桌面壳层（Tauri-PC / Rust）

| 技术 | 用途 |
|------|------|
| Tauri v2 | 桌面壳层框架 |
| tauri-plugin-http | HTTP 请求桥接 |
| tauri-plugin-store | 持久化存储 |
| tauri-plugin-dialog | 系统对话框 |
| tauri-plugin-opener | 系统打开 |
| lofty | 音频元数据解析 |
| walkdir | 递归目录遍历 |
| image | 封面图片处理 |
| Windows API (SMTC) | Windows 系统媒体传输控制 |
| objc2 (AppKit/MediaPlayer) | macOS 媒体控制中心 |
| mpris-server | Linux MPRIS 媒体控制 |

---

## 开发指南

### 代码规范

- **前端**：ESLint + Oxlint + Oxfmt + Simple Git Hooks
- **后端**：遵循 Spring Boot 惯例，Controller/DTO/VO 使用 Kotlin，Service 层使用 Java
- **提交规范**：[Conventional Commits](https://www.conventionalcommits.org/)

### 常用命令

```bash
# === Tauri-PC ===
cd Tauri-PC
pnpm dev              # Tauri 桌面开发模式
pnpm dev:web          # 纯 Web 开发（浏览器）
pnpm build            # 构建生产桌面应用
pnpm format           # 格式化代码
pnpm check            # 代码检查

# === Admin-Web ===
cd Admin-Web
pnpm dev              # 启动开发服务器
pnpm build            # 构建生产版本
pnpm typecheck        # TypeScript 类型检查
pnpm lint             # Lint 检查并修复
pnpm fmt              # 格式化代码

# === Backend ===
cd Backend
./mvnw spring-boot:run          # 启动开发服务器
./mvnw clean compile            # 编译
./mvnw clean package -DskipTests # 打包
./mvnw test                     # 运行测试

# === Embedding Service ===
cd Embedding-Service
uv sync                          # 安装依赖
uv run uvicorn app.main:app --reload  # 启动开发服务器
uv run python scripts/batch_embed.py --dry-run  # 查看缺少向量的歌曲
```

---

## 许可证

[MIT](LICENSE)
