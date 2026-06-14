"""CLI 批量模式：查找无向量歌曲 → 下载音频 → 提取特征 → 插入 pgvector。

用法:
    uv run python scripts/batch_embed.py              # 处理所有无向量歌曲
    uv run python scripts/batch_embed.py --dry-run    # 仅列出待处理歌曲
    uv run python scripts/batch_embed.py --limit 5    # 只处理前 5 首
"""

from __future__ import annotations

import argparse
import logging
import os
import sys
import time
import traceback

# 确保项目根目录在 sys.path 中，使 `app` 可导入
_SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
_PROJECT_DIR = os.path.dirname(_SCRIPT_DIR)
if _PROJECT_DIR not in sys.path:
    sys.path.insert(0, _PROJECT_DIR)

from app.services import db
from app.services import s3_client
from app.services import audio_features

logger = logging.getLogger("xmusic.embedding")


def setup_logging(verbose: bool = False) -> None:
    level = logging.DEBUG if verbose else logging.INFO
    logging.basicConfig(
        level=level,
        format="%(asctime)s [%(levelname)-7s] %(name)s - %(message)s",
        datefmt="%Y-%m-%d %H:%M:%S",
    )


def main() -> None:
    parser = argparse.ArgumentParser(description="XMusic 音频特征向量批量提取工具")
    parser.add_argument("--dry-run", action="store_true", help="仅列出缺少向量的歌曲")
    parser.add_argument("--limit", type=int, default=None, help="最多处理 N 首歌曲")
    parser.add_argument("--verbose", "-v", action="store_true", help="输出 DEBUG 级别日志")
    parser.add_argument("--keep-audio", action="store_true", help="保留下载的音频文件")
    args = parser.parse_args()

    setup_logging(args.verbose)

    if not db.table_exists():
        logger.error("song_embedding 表不存在！请先执行迁移 SQL。")
        sys.exit(1)

    songs = db.get_songs_without_embedding(limit=args.limit)
    if not songs:
        logger.info("所有歌曲都已有向量，无需处理。")
        return

    logger.info("共 %d 首歌曲需要生成向量", len(songs))
    if args.dry_run:
        for song_id, audio_key in songs:
            print(f"  song_id={song_id:>6}  audio_key={audio_key}")
        return

    success = 0
    failed = 0
    start_time = time.monotonic()

    for i, (song_id, audio_key) in enumerate(songs, 1):
        logger.info("── [%d/%d] song_id=%d ──", i, len(songs), song_id)
        local_path = None
        try:
            local_path = s3_client.download_audio(audio_key)
            embedding = audio_features.extract_features(local_path)
            db.insert_embedding(song_id, embedding)
            success += 1
        except Exception as e:
            logger.error("song_id=%d 处理失败: %s", song_id, e)
            if args.verbose:
                traceback.print_exc()
            failed += 1
        finally:
            if local_path and os.path.isfile(local_path) and not args.keep_audio:
                try:
                    os.remove(local_path)
                except OSError:
                    pass

    elapsed = time.monotonic() - start_time
    logger.info("完成！成功=%d 失败=%d 耗时=%.1fs", success, failed, elapsed)


if __name__ == "__main__":
    main()
