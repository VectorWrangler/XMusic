"""从环境变量 / .env 文件读取数据库和 S3 配置。"""

import os
from dotenv import load_dotenv

# 自动加载项目根目录下的 .env 文件（如果存在）
_ENV_PATH = os.path.join(os.path.dirname(__file__), "..", "..", ".env")
if os.path.isfile(_ENV_PATH):
    load_dotenv(_ENV_PATH, override=False)

# ── PostgreSQL ──────────────────────────────────────────────
DB_HOST: str = os.getenv("DB_HOST", "localhost")
DB_PORT: int = int(os.getenv("DB_PORT", "5532"))
DB_NAME: str = os.getenv("DB_NAME", "xmusic")
DB_USERNAME: str = os.getenv("DB_USERNAME", "xmusic_user")
DB_PASSWORD: str = os.getenv("DB_PASSWORD", "xmusic123")

# ── S3 (RustFS / MinIO) ────────────────────────────────────
S3_ENDPOINT: str = os.getenv("S3_ENDPOINT", "http://localhost:9001")
S3_REGION: str = os.getenv("S3_REGION", "us-east-1")
S3_ACCESS_KEY: str = os.getenv("S3_ACCESS_KEY", "xmusic")
S3_SECRET_KEY: str = os.getenv("S3_SECRET_KEY", "xmusic_123")
S3_BUCKET: str = os.getenv("S3_BUCKET", "xmusic")

# ── 处理 ───────────────────────────────────────────────────
BATCH_SIZE: int = int(os.getenv("BATCH_SIZE", "10"))
TEMP_DIR: str = os.getenv("TEMP_DIR", os.path.join(os.path.dirname(__file__), "..", "..", ".temp"))
