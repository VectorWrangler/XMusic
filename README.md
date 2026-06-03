# XMusic 🎵

> 基于 Tauri v2 + Vue 3 的现代化桌面音乐播放器

![Tauri](https://img.shields.io/badge/Tauri-2.x-FFC131?logo=tauri)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D?logo=vue.js)
![TypeScript](https://img.shields.io/badge/TypeScript-6-3178C6?logo=typescript)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite)
![Rust](https://img.shields.io/badge/Rust-2021-000000?logo=rust)

---

## 简介

**XMusic** 是一款面向桌面端的现代音乐播放器，使用 Tauri v2 构建跨平台壳层，Vue 3 + TypeScript 驱动前端界面。它不仅是一台音乐播放器，更是一个完整的多窗口音乐管理系统。

核心设计理念：

- **Apple Music 风格歌词**：集成 AMLL（Apple Music-like Lyrics）渲染引擎，带来精美的逐行动态歌词体验
- **多窗口架构**：支持主窗口 + 独立桌面歌词悬浮窗 + 播放状态同步测试窗口
- **深度可定制的主题系统**：明暗模式、Material Design 3 色彩系统、自定义背景图、封面跟随着色
- **本地 + 在线双模**：既可播放本地音乐文件，也可接入 API 获取在线曲库

---

## 功能特性

### 🎶 音乐播放

- 基于 **Web Audio API** 的自研音频引擎 (`AudioEngine`)，支持加载、播放、暂停、进度拖拽
- 倍速播放（0.5x–2x）、音量调节、静音切换
- 多种循环模式：列表循环、单曲循环、随机播放
- 频谱分析器，实时绘制音频频谱
- 可恢复播放状态（持久化到本地存储）

### 📃 Apple Music 风格歌词

- 使用 [`@applemusic-like-lyrics`](https://github.com/applemusic-like-lyrics) 全家桶
- 独立桌面歌词悬浮窗，支持字体、颜色、对齐方式自定义
- 歌词滚动同步、逐行动画

### 🎨 主题系统

- **明暗模式**：亮色 / 暗色 / 跟随系统
- **MD3 色彩方案**：基于 Material Color Utilities，自动生成 tonal palette，支持 `primary / secondary / tertiary / neutral / neutralVariant / error` 变体
- **自定义强调色**：自由选择主色
- **背景模式**：纯色 / 图片 / 视频，可调节缩放、遮罩透明度、模糊强度
- **封面跟随**：自动从封面图提取主题色并应用到界面

### 🔐 用户系统

- 注册 / 登录（密码或验证码）
- 邮箱验证
- Token 持久化（LocalForage 存取 refreshToken / accessToken）
- 收藏/喜欢歌曲

### 💾 本地音乐

- 扫描并管理本地音乐文件夹
- 支持多种音频格式（通过 Web Audio API 解码）
- 统计歌曲数量、总大小

### 📋 播放列表 & 收藏

- 播放队列管理与拖拽排序
- 收藏/取消收藏歌曲
- 播放历史记录

### 🔧 技术架构

- **壳层**：Tauri v2 + Rust（系统托盘、多窗口管理、HTTP 插件、Store 插件）
- **前端**：Vue 3 Script Setup + Composition API
- **状态管理**：Pinia（持久化插件 `pinia-plugin-persistedstate`）
- **UI 组件**：Naive UI
- **存储**：LocalForage（缓存 / 背景图 / Token）
- **HTTP 请求**：Axios + Tauri HTTP 插件
- **工具库**：VueUse / Day.js / Lodash-es / Fuse.js（模糊搜索）

---

## 多窗口架构

XMusic 使用 Tauri v2 的多窗口能力，在一个进程内管理多个独立窗口：

| 窗口            | 标签                     | 用途                                              |
| --------------- | ------------------------ | ------------------------------------------------- |
| 🖥 **主窗口**   | `main`                   | 完整播放器界面，1200×800 默认尺寸，无边框窗口设计 |
| 🎤 **桌面歌词** | `desktop_lyric`          | 独立悬浮歌词窗，可置顶、调整样式                  |
| 🧪 **同步测试** | `sync_player_state_test` | 播放状态同步测试窗口（开发用）                    |

窗口间通过 Tauri IPC + Rust 命令进行播放状态同步（`update_now_playing`、`sync_now_playing_position`）。

---

## 快速开始

### 环境要求

- [Node.js](https://nodejs.org/) >= 18
- [pnpm](https://pnpm.io/) >= 10
- [Rust](https://www.rust-lang.org/) (安装 Tauri 系统依赖)
- 系统依赖参考 [Tauri v2 官方文档](https://v2.tauri.app/start/prerequisites/)

### 安装与运行

```bash
# 克隆项目
git clone <your-repo-url>
cd xmusic

# 安装前端依赖
pnpm install

# 启动开发模式（桌面应用 + 热更新）
pnpm dev

# 仅启动 Web 开发模式（浏览器预览）
pnpm dev:web

# 构建生产版本
pnpm build

# 构建调试版本
pnpm build:debug
```

> 开发服务器默认运行在 `http://localhost:1420`

### 脚本说明

| 命令               | 用途                  |
| ------------------ | --------------------- |
| `pnpm dev`         | Tauri 桌面开发模式    |
| `pnpm dev:web`     | 纯 Web 开发（浏览器） |
| `pnpm build`       | 构建生产桌面应用      |
| `pnpm build:debug` | 构建调试桌面应用      |
| `pnpm build:web`   | 构建 Web 版本         |
| `pnpm format`      | 格式化代码            |
| `pnpm check`       | 代码检查              |

---

## 项目结构

```
xmusic/
├── src/                          # 前端主应用
│   ├── App.vue                   # 根组件
│   ├── main.ts                   # 入口文件
│   ├── router/                   # Vue Router 路由
│   ├── stores/                   # Pinia 状态管理
│   │   ├── auth/                 # 认证状态
│   │   ├── play.ts               # 播放状态
│   │   ├── lyric.ts              # 歌词状态
│   │   ├── theme.ts              # 主题状态
│   │   ├── ui.ts                 # UI 布局状态
│   │   ├── data.ts               # 数据缓存
│   │   ├── setting.ts            # 设置状态
│   │   └── status.ts             # 应用状态
│   ├── service/                  # 核心服务层
│   │   ├── audio-player/         # 音频播放引擎
│   │   │   ├── AudioEngine.ts    # Web Audio API 封装
│   │   │   ├── AudioManager.ts   # 播放管理器（单例）
│   │   │   ├── SpectrumAnalyzer.ts   # 频谱分析器
│   │   │   └── SpectrumManager.ts    # 频谱数据管理
│   │   ├── api/                  # API 接口
│   │   └── resource/             # 资源管理（Blob URL）
│   ├── components/               # 组件
│   │   ├── AMLL/                 # Apple Music 风格歌词渲染
│   │   ├── player/               # 播放器 UI
│   │   ├── layout/               # 布局组件
│   │   ├── list/                 # 列表组件
│   │   ├── search/               # 搜索组件
│   │   ├── card/                 # 卡片组件
│   │   ├── modal/                # 模态框
│   │   └── global/               # 全局组件
│   ├── views/                    # 页面视图
│   ├── composables/              # 组合式函数
│   ├── typings/                  # TypeScript 类型定义
│   ├── utils/                    # 工具函数
│   ├── directives/               # 自定义指令
│   ├── style/                    # 全局样式
│   └── assets/                   # 静态资源（图标、emoji、主题色）
├── windows/                      # 子窗口前端
│   ├── desktop_lyric/            # 桌面歌词悬浮窗
│   └── sync_player_state_test/   # 状态同步测试页
├── src-tauri/                    # Tauri Rust 后端
│   ├── src/
│   │   ├── main.rs               # 入口
│   │   ├── lib.rs                # Tauri Builder 配置
│   │   ├── commands/             # Tauri IPC 命令
│   │   ├── models/               # 数据结构
│   │   ├── services/             # Rust 服务层
│   │   ├── tray/                 # 系统托盘
│   │   ├── windows/              # 窗口管理
│   │   └── utils/                # 工具函数
│   └── tauri.conf.json           # Tauri 配置
├── public/                       # 公共静态资源
├── index.html                    # HTML 入口
├── vite.config.ts                # Vite 构建配置
├── package.json                  # 前端依赖
└── pnpm-workspace.yaml           # pnpm 工作区
```

---

## 技术栈

### 前端

| 技术                                           | 用途                   |
| ---------------------------------------------- | ---------------------- |
| **Vue 3** (Composition API + `<script setup>`) | UI 框架                |
| **TypeScript 6**                               | 类型安全               |
| **Vite 6** (vite-plus)                         | 构建工具               |
| **Pinia**                                      | 状态管理               |
| **Vue Router**                                 | 路由                   |
| **Naive UI**                                   | 组件库                 |
| **VueUse**                                     | Composition API 工具集 |
| **Axios**                                      | HTTP 请求              |
| **Day.js**                                     | 时间处理               |
| **Fuse.js**                                    | 模糊搜索               |
| **LocalForage**                                | 离线存储               |
| **Sass**                                       | CSS 预处理             |
| **AMLL**                                       | Apple Music 风格歌词   |

### 后端 / 壳层

| 技术                    | 用途                 |
| ----------------------- | -------------------- |
| **Tauri v2**            | 桌面壳层             |
| **Rust** (2021 edition) | 后端逻辑             |
| **tauri-plugin-http**   | HTTP 请求桥接        |
| **tauri-plugin-opener** | 系统打开             |
| **tauri-plugin-store**  | 持久化存储           |
| **Windows API** (Win32) | Windows 平台特殊支持 |

---

## 相关链接

- [Tauri v2 文档](https://v2.tauri.app/)
- [Vue 3 文档](https://vuejs.org/)
- [Naive UI](https://www.naiveui.com/)
- [Apple Music-like Lyrics](https://github.com/applemusic-like-lyrics)
- [Material Color Utilities](https://github.com/material-foundation/material-color-utilities)
- [Vite](https://vitejs.dev/)

---

## 许可证

[MIT](LICENSE)
