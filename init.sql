-- ==================== 用户相关 ====================

-- 1. 用户表
CREATE TABLE IF NOT EXISTS "user"
(
    "id"              BIGSERIAL PRIMARY KEY,
    "username"        VARCHAR(50)  NOT NULL UNIQUE,
    "password"        VARCHAR(100) NULL,
    "nickname"        VARCHAR(50)  NULL,
    "avatar_url"      VARCHAR(255) NULL DEFAULT 'avatar/default.jpg',
    "status"          VARCHAR(20)  NOT NULL,
    "email"           VARCHAR(100) NOT NULL UNIQUE,
    "qq_openid"       VARCHAR(100) NULL,
    "login_type"      VARCHAR(10)  NOT NULL,
    "register_time"   TIMESTAMP    NOT NULL,
    "update_time"     TIMESTAMP    NOT NULL,
    "last_login_time" TIMESTAMP    NULL,
    "ban_reason"      VARCHAR(255) NULL,
    "ban_end_time"    TIMESTAMP    NULL,

    CONSTRAINT "user_status_check" CHECK ("status" IN ('normal', 'disabled', 'banned', 'cancelled')),
    CONSTRAINT "user_login_type_check" CHECK ("login_type" IN ('system', 'qq'))
);

-- 2. 角色表
CREATE TABLE IF NOT EXISTS "role"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "code"        VARCHAR(20) NOT NULL UNIQUE,
    "name"        VARCHAR(20) NOT NULL,
    "create_time" TIMESTAMP   NOT NULL,
    "update_time" TIMESTAMP   NOT NULL,

    CONSTRAINT "role_code_check" CHECK ("code" IN ('user', 'admin'))
);

-- 3. 用户-角色关联表
CREATE TABLE IF NOT EXISTS "user_role"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "user_id"     BIGINT    NOT NULL,
    "role_id"     BIGINT    NOT NULL,
    "create_time" TIMESTAMP NOT NULL,

    CONSTRAINT "fk_user_role_user_id" FOREIGN KEY ("user_id") REFERENCES "user" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_user_role_role_id" FOREIGN KEY ("role_id") REFERENCES "role" ("id") ON DELETE CASCADE,
    CONSTRAINT "uk_user_role" UNIQUE ("user_id", "role_id")
);

-- 4. 用户信息表
CREATE TABLE IF NOT EXISTS "user_profile"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "user_id"     BIGINT       NOT NULL,
    "birthday"    DATE         NULL,
    "school"      VARCHAR(60)  NULL,
    "province"    VARCHAR(20)  NULL,
    "city"        VARCHAR(20)  NULL,
    "district"    VARCHAR(20)  NULL,
    "signature"   VARCHAR(255) NULL,
    "gender"      SMALLINT     NOT NULL,
    "phone"       VARCHAR(20)  NULL,
    "hobby"       VARCHAR(255) NULL,
    "create_time" TIMESTAMP    NOT NULL,
    "update_time" TIMESTAMP    NOT NULL,

    CONSTRAINT "fk_profile_user_id" FOREIGN KEY ("user_id") REFERENCES "user" ("id") ON DELETE CASCADE,
    CONSTRAINT "idx_user_id_unique" UNIQUE ("user_id"),
    CONSTRAINT "user_profile_gender_check" CHECK ("gender" IN (0, 1, 2))
);

-- ==================== 音乐核心表 ====================

-- 1. 艺人表
CREATE TABLE IF NOT EXISTS "artist"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "name"        VARCHAR(100) NOT NULL,
    "avatar_url"  VARCHAR(255) DEFAULT 'covers/artist/default.png',
    "intro"       TEXT,
    "user_id"     BIGINT       NULL,                     -- 关联本站用户ID
    "create_time" TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_artist_user_id" FOREIGN KEY ("user_id") REFERENCES "user" ("id") ON DELETE SET NULL,
    CONSTRAINT "uk_artist_user_id" UNIQUE ("user_id")
);

COMMENT ON TABLE "artist" IS '艺人/创作者';
COMMENT ON COLUMN "artist"."intro" IS '艺人简介';
COMMENT ON COLUMN "artist"."user_id" IS '若该艺人有平台账号则关联用户ID';

CREATE INDEX "idx_artist_name" ON "artist" ("name");

-- 2. 专辑表
CREATE TABLE IF NOT EXISTS "album"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "name"        VARCHAR(200) NOT NULL,
    "cover_url"   VARCHAR(255) DEFAULT 'covers/album/default.png',
    "create_time" TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE "album" IS '专辑';

-- 3. 专辑-艺人关联表（多对多）
CREATE TABLE IF NOT EXISTS "album_artist"
(
    "album_id"    BIGINT    NOT NULL,
    "artist_id"   BIGINT    NOT NULL,
    "create_time" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY ("album_id", "artist_id"),
    CONSTRAINT "fk_album_artist_album_id" FOREIGN KEY ("album_id") REFERENCES "album" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_album_artist_artist_id" FOREIGN KEY ("artist_id") REFERENCES "artist" ("id") ON DELETE CASCADE
);

COMMENT ON TABLE "album_artist" IS '专辑与艺人多对多关联';

CREATE INDEX "idx_album_artist_artist_id" ON "album_artist" ("artist_id");

-- 4. 歌曲表
CREATE TABLE IF NOT EXISTS "song"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "name"        VARCHAR(200) NOT NULL,
    "album_id"    BIGINT       NULL,                    -- 所属专辑（单专辑场景）
    "audio_url"   VARCHAR(255) NOT NULL,
    "file_size"   INTEGER      NULL,                    -- 单位：KB
    "duration"    INTEGER      NULL,                    -- 单位：毫秒
    "lyric"       TEXT         NULL,
    "mv"          BIGINT       DEFAULT 0,
    "play_count"  INTEGER      DEFAULT 0,
    "create_time" TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_song_album_id" FOREIGN KEY ("album_id") REFERENCES "album" ("id") ON DELETE SET NULL
);

COMMENT ON TABLE "song" IS '歌曲';
COMMENT ON COLUMN "song"."file_size" IS '音频文件大小（KB）';
COMMENT ON COLUMN "song"."duration" IS '歌曲时长（毫秒）';
COMMENT ON COLUMN "song"."lyric" IS '歌词文本';
COMMENT ON COLUMN "song"."mv" IS '关联MV的ID，0表示无MV';

CREATE INDEX "idx_song_album_id" ON "song" ("album_id");
CREATE INDEX "idx_song_play_count" ON "song" ("play_count");
CREATE INDEX "idx_song_create_time" ON "song" ("create_time");

-- 5. 歌曲-艺人关联表（多对多，无主次之分）
CREATE TABLE IF NOT EXISTS "song_artist"
(
    "song_id"     BIGINT    NOT NULL,
    "artist_id"   BIGINT    NOT NULL,
    "create_time" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY ("song_id", "artist_id"),
    CONSTRAINT "fk_song_artist_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_song_artist_artist_id" FOREIGN KEY ("artist_id") REFERENCES "artist" ("id") ON DELETE CASCADE
);

COMMENT ON TABLE "song_artist" IS '歌曲与艺人多对多关联';

CREATE INDEX "idx_song_artist_artist_id" ON "song_artist" ("artist_id");