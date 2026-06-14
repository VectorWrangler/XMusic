"""Pydantic 请求/响应模型。"""

from pydantic import BaseModel, Field


class GenerateRequest(BaseModel):
    song_id: int = Field(..., description="歌曲ID", ge=1)


class GenerateResponse(BaseModel):
    song_id: int
    status: str  # "ok" | "skipped" | "failed"
    message: str


class HealthResponse(BaseModel):
    status: str
    db_ok: bool
