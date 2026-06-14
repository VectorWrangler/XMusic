-- ============================================================
-- 迁移脚本 v1: 歌曲标签支持
-- ============================================================

BEGIN;

-- 1. playlist 表新增 tag 列（幂等）
ALTER TABLE playlist ADD COLUMN IF NOT EXISTS "tag" VARCHAR(30) DEFAULT NULL;
COMMENT ON COLUMN playlist."tag" IS '系统歌单标签：curated(精选)/pop(流行)/folk(民谣)/electronic(电音)/chinese(国风)';

-- 2. 更新 type 检查约束（幂等）
ALTER TABLE playlist DROP CONSTRAINT IF EXISTS ck_playlist_type;
ALTER TABLE playlist ADD CONSTRAINT ck_playlist_type CHECK ("type" IN ('NORMAL', 'FAVORITE', 'RECENT', 'SYSTEM'));

-- 3. 系统歌单唯一索引
CREATE UNIQUE INDEX IF NOT EXISTS uk_system_playlist_tag ON playlist ("tag") WHERE "type" = 'SYSTEM';
COMMENT ON COLUMN playlist."type" IS '歌单类型: NORMAL(普通)/FAVORITE(喜欢)/RECENT(最近播放)/SYSTEM(系统)';

-- 4. 歌曲标签表
CREATE TABLE IF NOT EXISTS "tag" (
    "id"            BIGSERIAL PRIMARY KEY,
    "tag"           VARCHAR(30)  NOT NULL UNIQUE,
    "name"          VARCHAR(50)  NOT NULL,
    "description"   VARCHAR(500) DEFAULT '',
    "song_limit"    INTEGER      NOT NULL DEFAULT 50,
    "enabled"       BOOLEAN      NOT NULL DEFAULT TRUE,
    "create_time"   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    "update_time"   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE "tag" IS '歌曲标签表';
COMMENT ON COLUMN "tag"."tag" IS '标签标识：curated(精选)/pop(流行)/folk(民谣)/electronic(电音)/chinese(国风)';
COMMENT ON COLUMN "tag"."name" IS '标签显示名称';
COMMENT ON COLUMN "tag"."description" IS '描述';
COMMENT ON COLUMN "tag"."song_limit" IS '歌曲数量上限';
COMMENT ON COLUMN "tag"."enabled" IS '是否启用';

-- 5. 标签种子歌曲表
CREATE TABLE IF NOT EXISTS "tag_playlist_seed" (
    "id"            BIGSERIAL PRIMARY KEY,
    "tag_id"        BIGINT       NOT NULL,
    "song_id"       BIGINT       NOT NULL,
    "sort_order"    INTEGER      NOT NULL DEFAULT 0,
    "create_time"   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_tag_playlist_seed_tag_id" FOREIGN KEY ("tag_id") REFERENCES "tag" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_tag_playlist_seed_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE,
    CONSTRAINT "uk_tag_playlist_seed_song" UNIQUE ("tag_id", "song_id")
);

COMMENT ON TABLE "tag_playlist_seed" IS '标签种子歌曲表';
COMMENT ON COLUMN "tag_seed"."tag_id" IS '关联标签ID';
COMMENT ON COLUMN "tag_seed"."song_id" IS '种子歌曲ID';
COMMENT ON COLUMN "tag_seed"."sort_order" IS '排序序号';

-- 6. 插入默认标签数据
INSERT INTO "tag" ("tag", "name", "description", "song_limit", "enabled")
VALUES
    ('curated', '精选', '每日精选好音乐', 50, TRUE),
    ('pop', '流行', '热门流行歌曲', 50, TRUE),
    ('folk', '民谣', '温暖民谣之声', 50, TRUE),
    ('electronic', '电音', '电子音乐精选', 50, TRUE),
    ('chinese', '国风', '国风音乐精选', 50, TRUE)
ON CONFLICT ("tag") DO NOTHING;

COMMIT;
