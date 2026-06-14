"""PostgreSQL / pgvector 数据库操作。"""

from __future__ import annotations

import logging
from typing import List, Tuple

import psycopg2
import psycopg2.extras
from pgvector.psycopg2 import register_vector

from app.core import config

logger = logging.getLogger(__name__)


def _connect():
    """创建数据库连接，并注册 pgvector 适配器。"""
    conn = psycopg2.connect(
        host=config.DB_HOST,
        port=config.DB_PORT,
        dbname=config.DB_NAME,
        user=config.DB_USERNAME,
        password=config.DB_PASSWORD,
    )
    register_vector(conn)
    return conn


def get_songs_without_embedding(limit: int | None = None) -> List[Tuple[int, str]]:
    """
    查询 song 表中还没有向量的歌曲。

    Returns:
        List of (song_id, audio_key) tuples.
    """
    sql = """
        SELECT s.id, s.audio_key
        FROM song s
        WHERE s.audio_key IS NOT NULL
          AND s.audio_key != ''
          AND NOT EXISTS (
              SELECT 1 FROM song_embedding se WHERE se.song_id = s.id
          )
        ORDER BY s.id
    """
    if limit is not None:
        sql += " LIMIT %s"

    with _connect() as conn:
        with conn.cursor() as cur:
            cur.execute(sql, (limit,) if limit is not None else None)
            rows = cur.fetchall()
    logger.info("Found %d songs without embedding%s", len(rows), f" (limit={limit})" if limit else "")
    return [(row[0], row[1]) for row in rows]


def insert_embedding(
    song_id: int,
    embedding: List[float],
    model: str = "librosa_mfcc_chroma_bpm",
    version: int = 1,
) -> None:
    """
    插入或更新歌曲特征向量（UPSERT）。

    Args:
        song_id: 歌曲 ID。
        embedding: 65 维特征向量（float 列表）。
        model: 模型名称。
        version: 向量版本号。
    """
    sql = """
        INSERT INTO song_embedding (song_id, embedding, model, version)
        VALUES (%s, %s::vector, %s, %s)
        ON CONFLICT (song_id) DO UPDATE
            SET embedding   = EXCLUDED.embedding,
                model       = EXCLUDED.model,
                version     = EXCLUDED.version,
                update_time = CURRENT_TIMESTAMP
    """
    with _connect() as conn:
        with conn.cursor() as cur:
            cur.execute(sql, (song_id, embedding, model, version))
        conn.commit()
    logger.debug("Inserted embedding for song_id=%d (dim=%d)", song_id, len(embedding))


def table_exists() -> bool:
    """检查 song_embedding 表是否存在。"""
    sql = """
        SELECT EXISTS (
            SELECT FROM information_schema.tables
            WHERE table_name = 'song_embedding'
        )
    """
    with _connect() as conn:
        with conn.cursor() as cur:
            cur.execute(sql)
            return cur.fetchone()[0]


def embedding_exists(song_id: int) -> bool:
    """检查指定歌曲是否已有特征向量。"""
    sql = "SELECT 1 FROM song_embedding WHERE song_id = %s LIMIT 1"
    with _connect() as conn:
        with conn.cursor() as cur:
            cur.execute(sql, (song_id,))
            return cur.fetchone() is not None


def get_audio_key(song_id: int) -> str | None:
    """查询歌曲的 audio_key。"""
    sql = "SELECT audio_key FROM song WHERE id = %s"
    with _connect() as conn:
        with conn.cursor() as cur:
            cur.execute(sql, (song_id,))
            row = cur.fetchone()
            return row[0] if row else None
