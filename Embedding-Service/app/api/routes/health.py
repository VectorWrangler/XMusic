"""健康检查端点。"""

from fastapi import APIRouter

from app.models.schemas import HealthResponse
from app.services import db

router = APIRouter(tags=["health"])


@router.get("/health", response_model=HealthResponse)
async def health():
    """健康检查。"""
    db_ok = False
    try:
        db_ok = db.table_exists()
    except Exception:
        pass
    return HealthResponse(
        status="ok" if db_ok else "degraded",
        db_ok=db_ok,
    )
