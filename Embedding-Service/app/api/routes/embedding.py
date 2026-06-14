"""特征向量生成端点。"""

import logging

from fastapi import APIRouter

from app.models.schemas import GenerateRequest, GenerateResponse
from app.services import embedding_worker

logger = logging.getLogger(__name__)

router = APIRouter(tags=["embedding"])


@router.post("/api/embedding/generate", response_model=GenerateResponse)
async def generate_embedding(req: GenerateRequest):
    """
    为指定歌曲生成特征向量。

    - 如果已有向量 → status="skipped"
    - 如果歌曲无 audio_key → status="failed"
    - 生成成功 → status="ok"
    """
    logger.info("Received generate request: song_id=%d", req.song_id)
    result = embedding_worker.generate_embedding(req.song_id)
    return GenerateResponse(**result)
