"""使用 librosa 提取 65 维音频特征向量。

特征组成（65 维）：
  - MFCC 均值    20 维
  - MFCC 标准差  20 维
  - Chroma 均值  12 维
  - Chroma 标准差 12 维
  - BPM（归一化） 1 维
"""

from __future__ import annotations

import logging
from typing import List

import numpy as np

logger = logging.getLogger(__name__)


def extract_features(audio_path: str, sr: int = 22050, duration: float | None = 60.0) -> List[float]:
    """
    从音频文件提取 65 维特征向量。

    Args:
        audio_path: 音频文件路径。
        sr: 重采样目标采样率（默认 22050 Hz）。
        duration: 分析时长上限（秒），None 表示全曲。默认 60 秒。

    Returns:
        65 维 float 列表。
    """
    import librosa

    logger.info("Loading audio: %s", audio_path)
    try:
        y, sr_actual = librosa.load(audio_path, sr=sr, duration=duration, mono=True)
    except Exception as e:
        raise ValueError(f"Failed to load audio file {audio_path}: {e}") from e

    if len(y) < sr_actual * 0.5:
        raise ValueError(f"Audio too short: {audio_path} ({len(y) / sr_actual:.1f}s)")

    logger.info("Audio loaded: duration=%.1fs, sr=%d, samples=%d", len(y) / sr_actual, sr_actual, len(y))

    # ── MFCC (20 维) ────────────────────────────────────────
    mfcc = librosa.feature.mfcc(y=y, sr=sr_actual, n_mfcc=20)
    mfcc_mean = np.mean(mfcc, axis=1)
    mfcc_std = np.std(mfcc, axis=1)

    # ── Chroma (12 维) ──────────────────────────────────────
    chroma = librosa.feature.chroma_stft(y=y, sr=sr_actual, n_chroma=12)
    chroma_mean = np.mean(chroma, axis=1)
    chroma_std = np.std(chroma, axis=1)

    # ── BPM (1 维) ──────────────────────────────────────────
    bpm = _estimate_bpm(y, sr_actual)
    bpm_normalized = np.array([bpm / 200.0])

    # ── 拼接 ────────────────────────────────────────────────
    embedding = np.concatenate([
        mfcc_mean,
        mfcc_std,
        chroma_mean,
        chroma_std,
        bpm_normalized,
    ]).astype(np.float32)

    assert len(embedding) == 65, f"Expected 65-dim embedding, got {len(embedding)}"
    logger.info("Extracted 65-dim embedding (MFCC+Chroma+BPM)")

    return embedding.tolist()


def _estimate_bpm(y: np.ndarray, sr: int) -> float:
    """估算 BPM，失败时返回默认值 120。"""
    import librosa
    try:
        onset_env = librosa.onset.onset_strength(y=y, sr=sr)
        tempo, _ = librosa.beat.beat_track(onset_envelope=onset_env, sr=sr)
        bpm = float(tempo) if tempo is not None and tempo > 0 else 120.0
    except Exception:
        bpm = 120.0
    logger.debug("Estimated BPM: %.1f", bpm)
    return bpm
