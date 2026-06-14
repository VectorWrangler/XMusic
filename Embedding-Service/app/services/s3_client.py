"""从 S3 兼容存储（RustFS / MinIO）下载音频文件。"""

from __future__ import annotations

import logging
import os

import boto3
from botocore.config import Config as BotoConfig

from app.core import config

logger = logging.getLogger(__name__)

_s3_client = None


def _get_client():
    """延迟初始化 S3 客户端（单例）。"""
    global _s3_client
    if _s3_client is None:
        _s3_client = boto3.client(
            "s3",
            endpoint_url=config.S3_ENDPOINT,
            region_name=config.S3_REGION,
            aws_access_key_id=config.S3_ACCESS_KEY,
            aws_secret_access_key=config.S3_SECRET_KEY,
            config=BotoConfig(
                signature_version="s3v4",
                retries={"max_attempts": 3, "mode": "standard"},
            ),
        )
    return _s3_client


def download_audio(audio_key: str, dest_dir: str | None = None) -> str:
    """
    从 S3 下载音频文件到本地临时目录。

    Args:
        audio_key: S3 对象 key（如 "audio/2025/01/xxx.mp3"）。
        dest_dir: 目标目录，默认使用 config.TEMP_DIR。

    Returns:
        本地文件路径。

    Raises:
        FileNotFoundError: S3 对象不存在。
    """
    client = _get_client()
    bucket = config.S3_BUCKET

    if dest_dir is None:
        dest_dir = config.TEMP_DIR
    os.makedirs(dest_dir, exist_ok=True)

    filename = os.path.basename(audio_key)
    local_path = os.path.join(dest_dir, filename)

    if os.path.isfile(local_path) and os.path.getsize(local_path) > 0:
        logger.debug("Audio already cached: %s", local_path)
        return local_path

    logger.info("Downloading s3://%s/%s → %s", bucket, audio_key, local_path)
    try:
        client.download_file(bucket, audio_key, local_path)
    except Exception as e:
        if os.path.isfile(local_path):
            os.remove(local_path)
        raise RuntimeError(f"Failed to download s3://{bucket}/{audio_key}: {e}") from e

    file_size = os.path.getsize(local_path)
    logger.info("Downloaded %s (%d bytes)", local_path, file_size)
    return local_path


def file_exists(audio_key: str) -> bool:
    """检查 S3 对象是否存在。"""
    client = _get_client()
    try:
        client.head_object(Bucket=config.S3_BUCKET, Key=audio_key)
        return True
    except Exception:
        return False
