# XMusic

全栈音乐播放器项目，采用 Monorepo 结构管理前后端。

## 目录结构

```
XMusic/
├── Tauri-PC/          # 前端 — Tauri + Vue 3 桌面客户端
│   ├── src/           # Vue 前端源码
│   ├── src-tauri/     # Rust Tauri 后台
│   └── windows/       # 独立窗口（桌面歌词等）
├── Backend/           # 后端 — Spring Boot + Kotlin
│   └── src/           # 服务端源码
└── .gitignore
```

## 技术栈

| 模块 | 技术 |
|------|------|
| Tauri-PC | Vue 3 + TypeScript + Vite + Tauri (Rust) |
| Backend  | Spring Boot + Kotlin + Maven |

## 开发

```bash
# Tauri-PC
cd Tauri-PC
pnpm install
pnpm tauri dev

# Backend
cd Backend
./mvnw spring-boot:run
```
