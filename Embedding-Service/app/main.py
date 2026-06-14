"""FastAPI 应用实例。

启动:
    uv run uvicorn app.main:app --host 0.0.0.0 --port 8000
"""

from __future__ import annotations

import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.api.routes import health, embedding
from app.services import db

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)-7s] %(name)s - %(message)s",
    datefmt="%Y-%m-%d %H:%M:%S",
)
logger = logging.getLogger("embedding-service")


@asynccontextmanager
async def lifespan(app: FastAPI):
    """启动时检查数据库连通性。"""
    logger.info("Embedding service starting...")
    try:
        if db.table_exists():
            logger.info("Database connection OK, song_embedding table exists")
        else:
            logger.error("song_embedding table does not exist!")
    except Exception as e:
        logger.error("Database connection failed: %s", e)
    yield
    logger.info("Embedding service shutting down.")


app = FastAPI(
    title="XMusic Embedding Service",
    description="按需生成歌曲音频特征向量（librosa MFCC+Chroma+BPM → pgvector）",
    version="0.1.0",
    lifespan=lifespan,
)

app.include_router(health.router)
app.include_router(embedding.router)
