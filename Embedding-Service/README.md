# XMusic Embedding Service

FastAPI 微服务：按需生成歌曲音频特征向量（librosa MFCC+Chroma+BPM → pgvector）。

## API

| 方法 | 路径 | 说明 |
|:---|:---|:---|
| `GET` | `/health` | 健康检查 |
| `POST` | `/api/embedding/generate` | 为指定歌曲生成特征向量 |

### POST /api/embedding/generate

```json
// Request
{"song_id": 123}

// Response
{"song_id": 123, "status": "ok", "message": "embedding generated"}
```

status 取值：`ok`（生成成功）| `skipped`（已有向量）| `failed`（无 audio_key 或下载/提取失败）

## 开发

```bash
cd embedding-service
uv sync
cp .env.example .env

# 启动服务
uv run uvicorn src.server:app --host 0.0.0.0 --port 8000 --reload

# 批量模式（CLI，处理所有缺少向量的歌曲）
uv run python -m src.main --dry-run
uv run python -m src.main --limit 10 -v
```

## 特征向量（65 维）

| 特征 | 维度 |
|:---|:---|
| MFCC 均值 | 20 |
| MFCC 标准差 | 20 |
| Chroma 均值 | 12 |
| Chroma 标准差 | 12 |
| BPM（归一化） | 1 |
