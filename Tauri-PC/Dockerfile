# ============================================
# XMusic Tauri-PC — Vite Dev Server (仅 Web 前端)
# ============================================
# 注意: Tauri 原生层（Rust）必须在宿主机运行，此容器仅提供 Vue3 Web 前端开发环境。
# 在容器内无法使用 Tauri API（窗口管理、文件系统、系统托盘等），
# 但可以开发和调试 UI 组件、路由、状态管理等纯 Web 功能。
#
# API 代理: vite.config.ts 中 /api → http://localhost:8080，
# 如需在容器内连 Backend，将 target 改为 http://backend:8080
# 或通过 VITE_TAURI_API_BASE 环境变量覆盖。
# ============================================

FROM node:22-alpine

WORKDIR /app

# 安装系统依赖（某些 native 模块需要）
RUN apk add --no-cache python3 make g++

# 启用 pnpm
RUN corepack enable && corepack prepare pnpm@latest --activate

# 先复制依赖文件，利用 Docker 缓存层
COPY pnpm-lock.yaml pnpm-workspace.yaml package.json ./

# 安装依赖（允许 native 构建）
RUN pnpm install --frozen-lockfile

# 复制源码
COPY . .

EXPOSE 1420

# 使用 dev:web（纯 Vite，不启动 Tauri 原生层）
# TAURI_DEV_HOST 让 Vite 绑定所有网卡，宿主机可访问
ENV TAURI_DEV_HOST=0.0.0.0
CMD ["pnpm", "dev:web"]
