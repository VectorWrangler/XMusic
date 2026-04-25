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

COMMENT ON TABLE "user" IS '用户账户表';
COMMENT ON COLUMN "user"."id" IS '用户ID（主键）';
COMMENT ON COLUMN "user"."username" IS '用户名（唯一）';
COMMENT ON COLUMN "user"."password" IS '密码（加密存储，第三方登录可为空）';
COMMENT ON COLUMN "user"."nickname" IS '用户昵称';
COMMENT ON COLUMN "user"."avatar_url" IS '头像URL';
COMMENT ON COLUMN "user"."status" IS '用户状态：normal-正常，disabled-禁用，banned-封禁，cancelled-注销';
COMMENT ON COLUMN "user"."email" IS '电子邮箱（唯一）';
COMMENT ON COLUMN "user"."qq_openid" IS 'QQ开放ID（QQ登录使用）';
COMMENT ON COLUMN "user"."login_type" IS '登录类型：system-系统账号，qq-QQ登录';
COMMENT ON COLUMN "user"."register_time" IS '注册时间';
COMMENT ON COLUMN "user"."update_time" IS '更新时间';
COMMENT ON COLUMN "user"."last_login_time" IS '最后登录时间';
COMMENT ON COLUMN "user"."ban_reason" IS '封禁原因';
COMMENT ON COLUMN "user"."ban_end_time" IS '封禁结束时间';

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

COMMENT ON TABLE "role" IS '角色表';
COMMENT ON COLUMN "role"."id" IS '角色ID（主键）';
COMMENT ON COLUMN "role"."code" IS '角色代码：user-普通用户，admin-管理员';
COMMENT ON COLUMN "role"."name" IS '角色名称';
COMMENT ON COLUMN "role"."create_time" IS '创建时间';
COMMENT ON COLUMN "role"."update_time" IS '更新时间';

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

COMMENT ON TABLE "user_role" IS '用户-角色关联表';
COMMENT ON COLUMN "user_role"."id" IS '关联ID（主键）';
COMMENT ON COLUMN "user_role"."user_id" IS '用户ID';
COMMENT ON COLUMN "user_role"."role_id" IS '角色ID';
COMMENT ON COLUMN "user_role"."create_time" IS '创建时间';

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

COMMENT ON TABLE "user_profile" IS '用户信息扩展表';
COMMENT ON COLUMN "user_profile"."id" IS '信息ID（主键）';
COMMENT ON COLUMN "user_profile"."user_id" IS '用户ID';
COMMENT ON COLUMN "user_profile"."birthday" IS '出生日期';
COMMENT ON COLUMN "user_profile"."school" IS '学校';
COMMENT ON COLUMN "user_profile"."province" IS '省份';
COMMENT ON COLUMN "user_profile"."city" IS '城市';
COMMENT ON COLUMN "user_profile"."district" IS '区县';
COMMENT ON COLUMN "user_profile"."signature" IS '个性签名';
COMMENT ON COLUMN "user_profile"."gender" IS '性别：0-未知，1-男，2-女';
COMMENT ON COLUMN "user_profile"."phone" IS '手机号码';
COMMENT ON COLUMN "user_profile"."hobby" IS '兴趣爱好';
COMMENT ON COLUMN "user_profile"."create_time" IS '创建时间';
COMMENT ON COLUMN "user_profile"."update_time" IS '更新时间';

-- ==================== 音乐核心表 ====================

-- 1. 艺人表
CREATE TABLE IF NOT EXISTS "artist"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "name"        VARCHAR(100) NOT NULL,
    "avatar_url"  VARCHAR(255) DEFAULT 'covers/artist/default.png',
    "intro"       TEXT,
    "user_id"     BIGINT       NULL,
    "create_time" TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_artist_user_id" FOREIGN KEY ("user_id") REFERENCES "user" ("id") ON DELETE SET NULL,
    CONSTRAINT "uk_artist_user_id" UNIQUE ("user_id")
);

COMMENT ON TABLE "artist" IS '艺人/创作者表';
COMMENT ON COLUMN "artist"."id" IS '艺人ID（主键）';
COMMENT ON COLUMN "artist"."name" IS '艺人名称';
COMMENT ON COLUMN "artist"."avatar_url" IS '艺人头像URL';
COMMENT ON COLUMN "artist"."intro" IS '艺人简介';
COMMENT ON COLUMN "artist"."user_id" IS '关联用户ID（若该艺人有平台账号）';
COMMENT ON COLUMN "artist"."create_time" IS '创建时间';

CREATE INDEX "idx_artist_name" ON "artist" ("name");

-- 2. 专辑表
CREATE TABLE IF NOT EXISTS "album"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "name"        VARCHAR(200) NOT NULL,
    "cover_url"   VARCHAR(255) DEFAULT 'covers/album/default.png',
    "create_time" TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE "album" IS '专辑表';
COMMENT ON COLUMN "album"."id" IS '专辑ID（主键）';
COMMENT ON COLUMN "album"."name" IS '专辑名称';
COMMENT ON COLUMN "album"."cover_url" IS '专辑封面URL';
COMMENT ON COLUMN "album"."create_time" IS '创建时间';

-- 3. 专辑-艺人关联表（多对多）
CREATE TABLE IF NOT EXISTS "album_artist"
(
    "album_id"    BIGINT NOT NULL,
    "artist_id"   BIGINT NOT NULL,
    "create_time" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY ("album_id", "artist_id"),
    CONSTRAINT "fk_album_artist_album_id" FOREIGN KEY ("album_id") REFERENCES "album" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_album_artist_artist_id" FOREIGN KEY ("artist_id") REFERENCES "artist" ("id") ON DELETE CASCADE
);

COMMENT ON TABLE "album_artist" IS '专辑-艺人关联表';
COMMENT ON COLUMN "album_artist"."album_id" IS '专辑ID';
COMMENT ON COLUMN "album_artist"."artist_id" IS '艺人ID';
COMMENT ON COLUMN "album_artist"."create_time" IS '创建时间';

CREATE INDEX "idx_album_artist_artist_id" ON "album_artist" ("artist_id");

-- 4. 歌曲表
CREATE TABLE IF NOT EXISTS "song"
(
    "id"           BIGSERIAL PRIMARY KEY,
    "name"         VARCHAR(200) NOT NULL,
    "album_id"     BIGINT       NULL,
    "audio_key"    VARCHAR(255) NOT NULL,
    "file_size"    INTEGER      NULL,
    "duration"     INTEGER      NULL,
    "mv"           BIGINT    DEFAULT 0,
    "play_count"   INTEGER   DEFAULT 0,
    "create_time"  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "update_time"  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_song_album_id" FOREIGN KEY ("album_id") REFERENCES "album" ("id") ON DELETE SET NULL
);

COMMENT ON TABLE "song" IS '歌曲表';
COMMENT ON COLUMN "song"."id" IS '歌曲ID（主键）';
COMMENT ON COLUMN "song"."name" IS '歌曲名称';
COMMENT ON COLUMN "song"."album_id" IS '所属专辑ID';
COMMENT ON COLUMN "song"."audio_key" IS '音频文件对象存储Key';
COMMENT ON COLUMN "song"."file_size" IS '文件大小（KB）';
COMMENT ON COLUMN "song"."duration" IS '歌曲时长（毫秒）';
COMMENT ON COLUMN "song"."mv" IS '关联MV ID（0表示无MV）';
COMMENT ON COLUMN "song"."play_count" IS '播放次数';
COMMENT ON COLUMN "song"."create_time" IS '创建时间';
COMMENT ON COLUMN "song"."update_time" IS '更新时间';

CREATE INDEX "idx_song_album_id" ON "song" ("album_id");
CREATE INDEX "idx_song_play_count" ON "song" ("play_count");
CREATE INDEX "idx_song_create_time" ON "song" ("create_time");

-- 5. 歌词表
CREATE TABLE IF NOT EXISTS "lyric"
(
    "id"              BIGSERIAL PRIMARY KEY,
    "song_id"         BIGINT       NOT NULL,
    "type"            VARCHAR(20)  NOT NULL,      -- 'original' 原文, 'translated' 翻译
    "format"          VARCHAR(10)  DEFAULT 'lrc', -- lrc, yrc, txt
    "content"         TEXT         NULL,          -- 原始格式歌词（带时间戳）
    "content_text"    TEXT         NULL,          -- 纯文本歌词（去掉时间戳，由后端维护）
    "content_fts"     TSVECTOR     NULL,          -- 纯文本歌词全文搜索向量（数据库自动维护）
    "create_time"     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    "update_time"     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_song_lyric_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE,
    CONSTRAINT "uk_song_lyric_song_type" UNIQUE ("song_id", "type")
);

COMMENT ON TABLE "lyric" IS '歌词表';
COMMENT ON COLUMN "lyric"."id" IS '歌词ID（主键）';
COMMENT ON COLUMN "lyric"."song_id" IS '歌曲ID';
COMMENT ON COLUMN "lyric"."type" IS '歌词类型: original(原文)/translated(翻译)';
COMMENT ON COLUMN "lyric"."format" IS '歌词格式: lrc/yrc/txt';
COMMENT ON COLUMN "lyric"."content" IS '原始格式歌词（带时间戳）';
COMMENT ON COLUMN "lyric"."content_text" IS '纯文本歌词（去掉时间戳，由后端维护）';
COMMENT ON COLUMN "lyric"."file_key" IS '歌词文件对象存储Key';
COMMENT ON COLUMN "lyric"."is_current" IS '是否为当前使用的版本';
COMMENT ON COLUMN "lyric"."content_fts" IS '纯文本歌词全文搜索向量（数据库自动维护）';
COMMENT ON COLUMN "lyric"."create_time" IS '创建时间';
COMMENT ON COLUMN "lyric"."update_time" IS '更新时间';

-- 创建索引
CREATE INDEX "idx_lyric_song_id" ON "lyric" ("song_id");
CREATE INDEX "idx_lyric_type" ON "lyric" ("type");
CREATE INDEX "idx_lyric_is_current" ON "lyric" ("is_current");
CREATE INDEX "idx_lyric_content_fts" ON "lyric" USING GIN ("content_fts");

-- 6. 歌曲-艺人关联表（多对多）
CREATE TABLE IF NOT EXISTS "song_artist"
(
    "song_id"     BIGINT NOT NULL,
    "artist_id"   BIGINT NOT NULL,
    "create_time" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY ("song_id", "artist_id"),
    CONSTRAINT "fk_song_artist_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_song_artist_artist_id" FOREIGN KEY ("artist_id") REFERENCES "artist" ("id") ON DELETE CASCADE
);

COMMENT ON TABLE "song_artist" IS '歌曲-艺人关联表';
COMMENT ON COLUMN "song_artist"."song_id" IS '歌曲ID';
COMMENT ON COLUMN "song_artist"."artist_id" IS '艺人ID';
COMMENT ON COLUMN "song_artist"."create_time" IS '创建时间';

-- 向量自动更新函数
CREATE OR REPLACE FUNCTION update_lyric_fts()
    RETURNS TRIGGER AS
$$
BEGIN
    -- 只对原文歌词建立全文搜索索引
    IF NEW."type" = 'original' AND NEW."content_text" IS NOT NULL THEN
        NEW."content_fts" = to_tsvector('simple', NEW."content_text");
    ELSE
        NEW."content_fts" = NULL;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION update_lyric_fts() IS '更新歌词全文搜索向量的触发器函数';

-- 触发器
CREATE TRIGGER trigger_update_lyric_fts
    BEFORE INSERT OR UPDATE OF "content_text", "type"
    ON "lyric"
    FOR EACH ROW
EXECUTE FUNCTION update_lyric_fts();

COMMENT ON TRIGGER trigger_update_lyric_fts ON "lyric" IS '插入或更新纯文本歌词时自动更新全文搜索向量';
