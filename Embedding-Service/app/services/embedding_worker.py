"""核心逻辑：为指定歌曲生成特征向量并写入 pgvector。"""

from __future__ import annotations

import logging
import os

from app.services import db
from app.services import s3_client
from app.services import audio_features

logger = logging.getLogger(__name__)


def generate_embedding(song_id: int) -> dict:
    """
    为指定歌曲生成特征向量并写入 pgvector。

    Args:
        song_id: 歌曲 ID。

    Returns:
        {"song_id": int, "status": "ok"|"skipped"|"failed", "message": str}
    """
    # 1. 检查是否已有向量
    if db.embedding_exists(song_id):
        logger.info("song_id=%d 已有向量，跳过", song_id)
        return {"song_id": song_id, "status": "skipped", "message": "embedding already exists"}

    # 2. 查询 audio_key
    audio_key = db.get_audio_key(song_id)
    if not audio_key:
        logger.warning("song_id=%d 无 audio_key，跳过", song_id)
        return {"song_id": song_id, "status": "failed", "message": "no audio_key"}

    # 3. 下载音频 → 提取特征 → 写入 pgvector
    local_path = None
    try:
        local_path = s3_client.download_audio(audio_key)
        embedding = audio_features.extract_features(local_path)
        db.insert_embedding(song_id, embedding)
        logger.info("song_id=%d 向量生成成功 (dim=%d)", song_id, len(embedding))
        return {"song_id": song_id, "status": "ok", "message": "embedding generated"}

    except Exception as e:
        logger.error("song_id=%d 向量生成失败: %s", song_id, e)
        return {"song_id": song_id, "status": "failed", "message": str(e)}

    finally:
        if local_path and os.path.isfile(local_path):
            try:
                os.remove(local_path)
            except OSError:
                pass
