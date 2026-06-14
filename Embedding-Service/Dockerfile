# XMusic Embedding Service — Python 微服务
# 构建: docker build -t xmusic-embedding-service -f Embedding-Service/Dockerfile .
# 运行: docker run -p 8000:8000 --env-file Embedding-Service/.env xmusic-embedding-service

FROM python:3.12-slim

WORKDIR /app

# 安装 uv
COPY --from=ghcr.io/astral-sh/uv:latest /uv /usr/local/bin/uv

# 先复制依赖声明，利用 Docker 缓存层
COPY Embedding-Service/pyproject.toml Embedding-Service/uv.lock ./

# 安装依赖（不构建项目本身，先装好依赖层）
RUN uv sync --frozen --no-install-project

# 复制源码
COPY Embedding-Service/app/ ./app/

# 安装项目本身
RUN uv sync --frozen

# 暴露端口
EXPOSE 8000

# 启动 FastAPI 服务
CMD ["uv", "run", "uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
