# XMusic 🎵

> 基于 Tauri v2 + Vue 3 的现代化桌面音乐播放器 — 融合 AI 聊天、Apple Music 风格歌词、跨平台媒体控制

![Tauri](https://img.shields.io/badge/Tauri-2.x-FFC131?logo=tauri)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D?logo=vue.js)
![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript)
![Vite](https://img.shields.io/badge/Vite-6-646CFF?logo=vite)
![Rust](https://img.shields.io/badge/Rust-2021-000000?logo=rust)

---

## 简介

**XMusic** 是一款面向桌面端的现代音乐播放器，使用 Tauri v2 构建跨平台壳层，Vue 3 + TypeScript 驱动前端界面。它不仅是一台音乐播放器，更是一个集播放、发现、管理、AI 交互于一体的多窗口音乐管理系统。

核心设计理念：

- **Apple Music 风格歌词**：集成 AMLL（Apple Music-like Lyrics）渲染引擎，基于 PixiJS 渲染，带来精美的逐行动态歌词体验
- **多窗口架构**：支持主窗口 + 独立桌面歌词悬浮窗 + 播放状态同步测试窗口
- **深度可定制的主题系统**：明暗模式、Material Design 3 色彩系统、自定义背景图、封面跟随着色
- **本地 + 在线双模**：既可播放本地音乐文件，也可通过 API 获取在线曲库
- **AI 音乐助手**：内置 AI 聊天助手"小乐"，支持 Markdown 渲染，可作为独立页面或浮动面板随时唤起
- **跨平台媒体控制**：Windows SMTC、macOS MPNowPlayingInfoCenter、Linux MPRIS 全平台系统媒体集成

---

## 功能特性

### 🎶 音乐播放

- 基于 **Web Audio API** 的自研音频引擎（`AudioEngine`），支持加载、播放、暂停、进度拖拽
- 倍速播放（0.5×–2×）、音量调节、静音切换
- 多种循环模式：列表循环、单曲循环、随机播放
- 频谱分析器，实时绘制音频频谱
- 可恢复播放状态（持久化到本地存储）

### 📃 Apple Music 风格歌词

- 使用 [`@applemusic-like-lyrics`](https://github.com/applemusic-like-lyrics) 全家桶（`core` + `lyric` + `pixi`）
- 支持 LRC / YRC 歌词格式解析
- 独立桌面歌词悬浮窗，支持字体、颜色、对齐方式自定义
- 歌词滚动同步、逐行动画、双语歌词合并显示

### 🎨 主题系统

- **明暗模式**：亮色 / 暗色 / 跟随系统
- **MD3 色彩方案**：基于 Material Color Utilities，自动生成 tonal palette，支持 `primary / secondary / tertiary / neutral / neutralVariant / error` 变体
- **自定义强调色**：自由选择主色
- **背景模式**：纯色 / 图片 / 视频，可调节缩放、遮罩透明度、模糊强度
- **封面跟随**：自动从封面图提取主题色并应用到界面

### 🤖 AI 聊天助手

- 内置 AI 音乐助手"**小乐**"（Xiao Le），提供音乐推荐、问答等服务
- 两种交互方式：
  - **浮动面板**（`ChatPanel`）：从右下角滑入，可在任何页面随时唤起
  - **独立页面**（`/chat` 路由）：全屏聊天界面，支持 Markdown 渲染
- 基于 `markdown-it` 渲染 AI 回复，支持代码块、列表等格式
- 对话历史管理，支持清空对话

### 🔍 搜索

- 顶部导航栏搜索输入框，支持搜索历史记录
- 搜索结果页（`/search` 路由），按歌曲/歌单/歌手/专辑/视频分类展示
- 基于 API 的在线搜索 + 基于 Fuse.js 的本地模糊搜索

### 🔐 用户系统

- 注册 / 登录（密码或验证码）
- 邮箱验证
- Token 持久化（LocalForage 存取 refreshToken / accessToken）
- 收藏 / 喜欢歌曲，同步至服务端

### 💾 本地音乐

- 使用 Rust 后端（`walkdir` + `lofty`）扫描并管理本地音乐文件夹
- 支持多种音频格式，自动提取元数据（标题、艺术家、专辑、封面）
- 扫描并缓存本地歌词文件（LRC 格式）
- 统计歌曲数量、总大小

### 🖥️ 跨平台系统媒体集成

- **Windows**：SMTC（System Media Transport Controls）— 系统音量弹窗显示当前播放信息，支持键盘媒体键控制
- **macOS**：MPNowPlayingInfoCenter — Control Center / Touch Bar 集成
- **Linux**：MPRIS（Media Player Remote Interfacing Specification）— GNOME 媒体控制集成
- 双向同步：应用播放状态 ↔ 系统媒体控件

### 📋 播放列表 & 历史

- 播放队列管理与拖拽排序
- 收藏 / 取消收藏歌曲
- 播放历史记录（Pinia + IndexedDB 双层缓存）
- 每日推荐歌曲

### 🔧 技术架构

- **壳层**：Tauri v2 + Rust（系统托盘、多窗口管理、HTTP/Store/Dialog/Opener 插件）
- **前端**：Vue 3 Script Setup + Composition API
- **状态管理**：Pinia（持久化插件 `pinia-plugin-persistedstate`）
- **UI 组件**：Naive UI
- **存储**：LocalForage（缓存 / 背景图 / Token）
- **HTTP 请求**：Axios + Tauri HTTP 插件
- **工具库**：VueUse / Day.js / Lodash-es / Fuse.js（模糊搜索）/ markdown-it（Markdown 渲染）

---

## 多窗口架构

XMusic 使用 Tauri v2 的多窗口能力，在一个进程内管理多个独立窗口：

| 窗口 | 标签 | 用途 |
| --- | --- | --- |
| 🖥 **主窗口** | `main` | 完整播放器界面，1200×800 默认尺寸，无边框窗口设计 |
| 🎤 **桌面歌词** | `desktop_lyric` | 独立悬浮歌词窗，可置顶、调整样式，透明背景无边框 |
| 🧪 **同步测试** | `sync_player_state_test` | 播放状态同步测试窗口（开发用） |

**窗口间通信机制：**
- Tauri IPC + Rust 命令进行播放状态同步（`update_now_playing`、`sync_now_playing_position`）
- 前端 `SyncPlayerState.ts` 以约 5fps 频率向子窗口同步播放状态
- 子窗口共享模块 `windows/shared/` 统一处理状态同步逻辑
- 桌面歌词窗口支持反向 IPC 事件：点击聚焦主窗口、远程控制（上一首/下一首/播放暂停）

---

## 快速开始

### 环境要求

- [Node.js](https://nodejs.org/) >= 18
- [pnpm](https://pnpm.io/) >= 10
- [Rust](https://www.rust-lang.org/)（安装 Tauri 系统依赖）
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

| 命令 | 用途 |
| --- | --- |
| `pnpm dev` | Tauri 桌面开发模式 |
| `pnpm dev:web` | 纯 Web 开发（浏览器） |
| `pnpm build` | 构建生产桌面应用 |
| `pnpm build:debug` | 构建调试桌面应用 |
| `pnpm build:web` | 构建 Web 版本 |
| `pnpm preview` | 预览 Web 构建 |
| `pnpm format` | 格式化代码 |
| `pnpm check` | 代码检查 |

---

## 项目结构

```
xmusic/
├── src/                              # 前端主应用
│   ├── App.vue                       # 根组件
│   ├── main.ts                       # 入口文件
│   ├── router/                       # Vue Router 路由
│   │   └── index.ts                  #   ～15 条路由定义
│   ├── stores/                       # Pinia 状态管理
│   │   ├── auth/                     #   认证状态（登录/Token/用户信息）
│   │   ├── play.ts                   #   播放状态（队列/进度/循环模式）
│   │   ├── lyric.ts                  #   歌词状态（获取/解析/缓存）
│   │   ├── theme.ts                  #   主题状态（MD3 色彩/背景）
│   │   ├── ui.ts                     #   UI 布局状态
│   │   ├── data.ts                   #   数据缓存（历史/收藏/推荐）
│   │   ├── setting.ts                #   应用设置
│   │   ├── status.ts                 #   应用状态（FM模式/窗口开关）
│   │   └── local.ts                  #   本地音乐数据
│   ├── service/                      # 核心服务层
│   │   ├── audio-player/             #   音频播放引擎
│   │   │   ├── AudioEngine.ts        #     Web Audio API 封装
│   │   │   ├── AudioManager.ts       #     播放管理器（单例）
│   │   │   ├── SpectrumAnalyzer.ts   #     频谱分析器
│   │   │   ├── SpectrumManager.ts    #     频谱数据管理
│   │   │   └── SyncPlayerState.ts    #     多窗口状态同步
│   │   ├── api/                      #   API 接口（auth/agent/song/album/...）
│   │   └── resource/                 #   资源管理（Blob URL）
│   ├── components/                   # 组件
│   │   ├── AMLL/                     #   Apple Music 风格歌词渲染（PixiJS）
│   │   ├── player/                   #   播放器 UI（主播放栏、全屏播放器、歌词）
│   │   ├── layout/                   #   布局组件（侧栏、导航、LOGO、用户）
│   │   ├── chat/                     #   AI 聊天浮动面板
│   │   ├── list/                     #   列表组件（歌单、歌曲、封面、歌手）
│   │   ├── search/                   #   搜索输入框
│   │   ├── card/                     #   卡片组件（歌单卡、歌曲卡）
│   │   ├── modal/                    #   模态框（登录、播放列表、本地目录...）
│   │   ├── Menu/                     #   右键菜单
│   │   └── global/                   #   全局组件（Provider、虚拟滚动、图片...）
│   ├── views/                        # 页面视图
│   │   ├── home.vue                  #   首页
│   │   ├── daily-songs.vue           #   每日推荐
│   │   ├── history.vue               #   播放历史
│   │   ├── liked.vue                 #   喜欢列表
│   │   ├── local.vue                 #   本地音乐
│   │   ├── theme.vue                 #   主题设置
│   │   ├── chat/index.vue            #   AI 聊天页面
│   │   ├── search/                   #   搜索结果（布局 + 歌曲/歌手/...标签页）
│   │   ├── artist/detail.vue         #   歌手详情
│   │   └── status/                   #   错误页面（403、404）
│   ├── composables/                  # 组合式函数
│   │   ├── useChat.ts                #   AI 聊天逻辑
│   │   ├── useLyricSync.ts           #   歌词时间同步
│   │   ├── useDesktopLyricEvents.ts  #   桌面歌词 IPC 事件
│   │   ├── useExternalMediaSync.ts   #   系统媒体控制同步
│   │   ├── useSongMenu.ts            #   右键菜单
│   │   ├── useTimeFormat.ts          #   时间格式化
│   │   └── list/                     #   列表工具（操作/详情/滚动/搜索）
│   ├── typings/                      # TypeScript 类型定义
│   ├── utils/                        # 工具函数
│   ├── directives/                   # 自定义指令（防抖、开发环境限定）
│   ├── style/                        # 全局样式
│   └── assets/                       # 静态资源
├── windows/                          # 子窗口前端
│   ├── desktop_lyric/                #   桌面歌词悬浮窗
│   ├── sync_player_state_test/       #   状态同步测试页
│   └── shared/                       #   子窗口共享模块（状态同步、歌词工具）
├── src-tauri/                        # Tauri Rust 后端
│   ├── src/
│   │   ├── main.rs                   #   入口
│   │   ├── lib.rs                    #   Tauri Builder 配置
│   │   ├── commands/                 #   IPC 命令（窗口/播放状态/本地音乐/媒体控制）
│   │   ├── models/                   #   数据结构
│   │   ├── services/                 #   服务层（本地音乐/播放状态/系统媒体）
│   │   │   └── external_media/       #     跨平台系统媒体集成
│   │   │       └── sys_media/        #       Windows/MacOS/Linux 各平台实现
│   │   ├── tray/                     #   系统托盘
│   │   ├── windows/                  #   窗口管理
│   │   └── utils/                    #   工具函数
│   └── tauri.conf.json               #   Tauri 配置
├── public/                           # 公共静态资源
├── index.html                        # HTML 入口
├── vite.config.ts                    # Vite 构建配置
├── package.json                      # 前端依赖
└── pnpm-workspace.yaml               # pnpm 工作区
```

---

## 技术栈

### 前端

| 技术 | 用途 |
| --- | --- |
| **Vue 3** (Composition API + `<script setup>`) | UI 框架 |
| **TypeScript 5** | 类型安全 |
| **Vite 6** | 构建工具 |
| **Pinia** | 状态管理 |
| **Vue Router** | 路由 |
| **Naive UI** | 组件库 |
| **VueUse** | Composition API 工具集 |
| **Axios** | HTTP 请求 |
| **markdown-it** | Markdown 渲染（AI 聊天） |
| **PixiJS 7** | WebGL 渲染（AMLL 歌词背景） |
| **Day.js** | 时间处理 |
| **Fuse.js** | 模糊搜索 |
| **LocalForage** | IndexedDB 离线存储 |
| **Sass** | CSS 预处理 |
| **AMLL** | Apple Music 风格歌词（core + lyric + pixi） |

### 后端 / 壳层

| 技术 | 用途 |
| --- | --- |
| **Tauri v2** | 桌面壳层 |
| **Rust** (2021 edition) | 后端逻辑 |
| **tauri-plugin-http** | HTTP 请求桥接 |
| **tauri-plugin-opener** | 系统打开 |
| **tauri-plugin-store** | 持久化存储 |
| **tauri-plugin-dialog** | 系统对话框 |
| **lofty** | 音频元数据解析（本地音乐） |
| **walkdir** | 递归目录遍历 |
| **image** | 封面图片处理 |
| **Windows API** (SMTC) | Windows 系统媒体传输控制 |
| **objc2** (AppKit / MediaPlayer) | macOS 媒体控制中心集成 |
| **mpris-server** | Linux GNOME 媒体控制集成 |

---

## 相关链接

- [Tauri v2 文档](https://v2.tauri.app/)
- [Vue 3 文档](https://vuejs.org/)
- [Naive UI](https://www.naiveui.com/)
- [Apple Music-like Lyrics](https://github.com/applemusic-like-lyrics)
- [Material Color Utilities](https://github.com/material-foundation/material-color-utilities)
- [Vite](https://vitejs.dev/)
- [PixiJS](https://pixijs.com/)

---

## 许可证

[MIT](LICENSE)
