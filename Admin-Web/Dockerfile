# ============================================
# XMusic Admin-Web — 多阶段 Docker 构建
# ============================================
# 阶段 1: pnpm + Vite 构建
# 阶段 2: Nginx 静态托管 + API 反向代理
# ============================================

# ---------- 阶段 1: 构建 ----------
FROM node:22-alpine AS builder

WORKDIR /app

# 启用 pnpm
RUN corepack enable && corepack prepare pnpm@latest --activate

# 先复制依赖文件，利用 Docker 缓存层
COPY pnpm-lock.yaml pnpm-workspace.yaml package.json .npmrc ./
COPY packages/ ./packages/

# 安装依赖
RUN pnpm install --frozen-lockfile

# 复制源码
COPY . .

# 生产构建（--mode docker 加载 .env + .env.docker）
RUN pnpm build --mode docker

# ---------- 阶段 2: Nginx ----------
FROM nginx:1.27-alpine

# 删除默认配置
RUN rm /etc/nginx/conf.d/default.conf

# 复制自定义 nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
