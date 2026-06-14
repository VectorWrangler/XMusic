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
    "id"          BIGSERIAL PRIMARY KEY,
    "name"        VARCHAR(200) NOT NULL,
    "album_id"    BIGINT       NULL,
    "audio_key"   VARCHAR(255) NOT NULL,
    "file_size"   INTEGER      NULL,
    "duration"    INTEGER      NULL,
    "mv"          BIGINT    DEFAULT 0,
    "play_count"  INTEGER   DEFAULT 0,
    "create_time" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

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
    "id"           BIGSERIAL PRIMARY KEY,
    "song_id"      BIGINT      NOT NULL,
    "type"         VARCHAR(20) NOT NULL,      -- 'original' 原文, 'translated' 翻译
    "format"       VARCHAR(10) DEFAULT 'lrc', -- lrc, yrc, txt
    "lyric_key"    VARCHAR(255) NULL,          -- 歌词文件 S3 Key
    "content_text" TEXT        NULL,          -- 纯文本歌词（用于全文搜索，由后端维护）
    "content_fts"  TSVECTOR    NULL,          -- 纯文本歌词全文搜索向量（数据库自动维护）
    "create_time"  TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    "update_time"  TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,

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

-- ==================== 歌单相关表 ====================

-- 7. 歌单表
CREATE TABLE IF NOT EXISTS "playlist"
(
    "id"          BIGSERIAL PRIMARY KEY,
    "user_id"     BIGINT       NOT NULL,
    "name"        VARCHAR(100) NOT NULL,
    "type"        VARCHAR(20)  NOT NULL DEFAULT 'NORMAL',
    "privacy"     SMALLINT     NOT NULL DEFAULT 0,
    "cover_url"   VARCHAR(255)          DEFAULT 'covers/playlist/default.png',
    "description" TEXT,
    "song_count"  INTEGER               DEFAULT 0,
    "play_count"  INTEGER               DEFAULT 0,
    "tag"         VARCHAR(30)            DEFAULT NULL,
    "create_time" TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,

    -- 外键约束
    CONSTRAINT "fk_playlist_user_id" FOREIGN KEY ("user_id") REFERENCES "user" ("id") ON DELETE CASCADE,

    -- 检查约束
    CONSTRAINT "ck_playlist_type" CHECK ("type" IN ('NORMAL', 'FAVORITE', 'RECENT', 'SYSTEM')),
    CONSTRAINT "ck_playlist_privacy" CHECK ("privacy" IN (0, 1, 2))
);

-- 表注释
COMMENT ON TABLE "playlist" IS '歌单表';

-- 字段注释
COMMENT ON COLUMN "playlist"."id" IS '歌单ID（主键）';
COMMENT ON COLUMN "playlist"."user_id" IS '创建用户ID';
COMMENT ON COLUMN "playlist"."name" IS '歌单名称';
COMMENT ON COLUMN "playlist"."type" IS '歌单类型: NORMAL(普通)/FAVORITE(喜欢)/RECENT(最近播放)';
COMMENT ON COLUMN "playlist"."privacy" IS '隐私设置: 0-公开, 1-仅自己可见, 2-仅粉丝可见';
COMMENT ON COLUMN "playlist"."cover_url" IS '歌单封面URL';
COMMENT ON COLUMN "playlist"."description" IS '歌单描述';
COMMENT ON COLUMN "playlist"."tag" IS '歌单风格标签：curated(精选)/pop(流行)/folk(民谣)/electronic(电音)/chinese(国风)';
COMMENT ON COLUMN "playlist"."song_count" IS '歌曲数量（冗余字段）';
COMMENT ON COLUMN "playlist"."play_count" IS '歌单播放次数';
COMMENT ON COLUMN "playlist"."create_time" IS '创建时间';
COMMENT ON COLUMN "playlist"."update_time" IS '更新时间';

-- 普通索引
CREATE INDEX "idx_playlist_user_id" ON "playlist" ("user_id");
CREATE INDEX "idx_playlist_type" ON "playlist" ("type");
CREATE INDEX "idx_playlist_privacy" ON "playlist" ("privacy");
CREATE INDEX "idx_playlist_create_time" ON "playlist" ("create_time");
CREATE INDEX "idx_playlist_play_count" ON "playlist" ("play_count");
CREATE INDEX "idx_playlist_update_time" ON "playlist" ("update_time");

-- 复合索引
CREATE INDEX "idx_playlist_user_type" ON "playlist" ("user_id", "type");
CREATE INDEX "idx_playlist_user_privacy" ON "playlist" ("user_id", "privacy");
CREATE INDEX "idx_playlist_type_privacy" ON "playlist" ("type", "privacy");

-- 唯一约束：每个用户只能有一个 FAVORITE 歌单
CREATE UNIQUE INDEX "uk_user_favorite_playlist"
    ON "playlist" ("user_id")
    WHERE "type" = 'FAVORITE';

-- 唯一约束：每个风格标签只能有一个 SYSTEM 歌单
CREATE UNIQUE INDEX "uk_system_playlist_tag"
    ON "playlist" ("tag")
    WHERE "type" = 'SYSTEM';


-- 8. 歌单歌曲关联表
CREATE TABLE IF NOT EXISTS "playlist_song"
(
    "playlist_id" BIGINT NOT NULL,
    "song_id"     BIGINT NOT NULL,
    "sort_order"  INTEGER   DEFAULT 0,
    "create_time" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY ("playlist_id", "song_id"),

    -- 外键约束
    CONSTRAINT "fk_playlist_song_playlist_id" FOREIGN KEY ("playlist_id") REFERENCES "playlist" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_playlist_song_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE
);

-- 表注释
COMMENT ON TABLE "playlist_song" IS '歌单歌曲关联表';

-- 字段注释
COMMENT ON COLUMN "playlist_song"."playlist_id" IS '歌单ID';
COMMENT ON COLUMN "playlist_song"."song_id" IS '歌曲ID';
COMMENT ON COLUMN "playlist_song"."sort_order" IS '排序序号';
COMMENT ON COLUMN "playlist_song"."create_time" IS '添加时间';

-- 索引
CREATE INDEX "idx_playlist_song_song_id" ON "playlist_song" ("song_id");
CREATE INDEX "idx_playlist_song_sort_order" ON "playlist_song" ("playlist_id", "sort_order");
CREATE INDEX "idx_playlist_song_create_time" ON "playlist_song" ("create_time");

-- 歌词向量自动更新函数（用于全文搜索）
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


-- ==================== 触发器：自动更新歌单歌曲数量 ====================

-- 创建函数：更新歌单歌曲数量
CREATE OR REPLACE FUNCTION update_playlist_song_count()
    RETURNS TRIGGER AS
$$
BEGIN
    IF TG_OP = 'INSERT' THEN
        UPDATE playlist
        SET song_count  = song_count + 1,
            update_time = CURRENT_TIMESTAMP
        WHERE id = NEW.playlist_id;
    ELSIF TG_OP = 'DELETE' THEN
        UPDATE playlist
        SET song_count  = song_count - 1,
            update_time = CURRENT_TIMESTAMP
        WHERE id = OLD.playlist_id;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器：自动更新歌单歌曲数量
CREATE TRIGGER trigger_update_playlist_song_count
    AFTER INSERT OR DELETE
    ON playlist_song
    FOR EACH ROW
EXECUTE FUNCTION update_playlist_song_count();

-- ==================== 触发器：自动设置 sort_order ====================

-- 创建函数：插入时自动设置 sort_order（追加到末尾）
CREATE OR REPLACE FUNCTION set_playlist_song_sort_order()
    RETURNS TRIGGER AS
$$
BEGIN
    SELECT COALESCE(MAX(sort_order), -1) + 1
    INTO NEW.sort_order
    FROM playlist_song
    WHERE playlist_id = NEW.playlist_id;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器：插入时自动设置排序号
CREATE TRIGGER trigger_set_playlist_song_sort_order
    BEFORE INSERT
    ON playlist_song
    FOR EACH ROW
EXECUTE FUNCTION set_playlist_song_sort_order();

-- ==================== 触发器：删除后重新整理 sort_order ====================

-- 创建函数：删除歌曲后重新整理 sort_order（保持排序连续）
CREATE OR REPLACE FUNCTION reorder_playlist_song_sort_order()
    RETURNS TRIGGER AS
$$
BEGIN
    WITH reordered AS (SELECT song_id, ROW_NUMBER() OVER (ORDER BY sort_order, create_time) - 1 AS new_order
                       FROM playlist_song
                       WHERE playlist_id = OLD.playlist_id)
    UPDATE playlist_song
    SET sort_order = reordered.new_order
    FROM reordered
    WHERE playlist_song.playlist_id = OLD.playlist_id
      AND playlist_song.song_id = reordered.song_id;

    RETURN OLD;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器：删除后重新整理排序
CREATE TRIGGER trigger_reorder_playlist_song
    AFTER DELETE
    ON playlist_song
    FOR EACH ROW
EXECUTE FUNCTION reorder_playlist_song_sort_order();

-- ==================== 存储过程：移动歌曲排序 ====================

-- 使用方式：SELECT move_playlist_song(playlist_id, song_id, new_position);
CREATE OR REPLACE FUNCTION move_playlist_song(
    p_playlist_id BIGINT,
    p_song_id BIGINT,
    p_new_position INTEGER -- 新位置，从 0 开始
)
    RETURNS VOID AS
$$
DECLARE
    v_old_order INTEGER;
    v_max_order INTEGER;
BEGIN
    -- 获取当前排序号
    SELECT sort_order
    INTO v_old_order
    FROM playlist_song
    WHERE playlist_id = p_playlist_id
      AND song_id = p_song_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Song not found in playlist';
    END IF;

    -- 获取最大排序号
    SELECT COALESCE(MAX(sort_order), 0)
    INTO v_max_order
    FROM playlist_song
    WHERE playlist_id = p_playlist_id;

    -- 边界检查
    IF p_new_position < 0 THEN
        p_new_position := 0;
    ELSIF p_new_position > v_max_order THEN
        p_new_position := v_max_order;
    END IF;

    -- 不需要移动
    IF v_old_order = p_new_position THEN
        RETURN;
    END IF;

    -- 移动排序
    IF v_old_order < p_new_position THEN
        -- 向后移动：中间的歌向前移一位
        UPDATE playlist_song
        SET sort_order = sort_order - 1
        WHERE playlist_id = p_playlist_id
          AND sort_order > v_old_order
          AND sort_order <= p_new_position;
    ELSE
        -- 向前移动：中间的歌向后移一位
        UPDATE playlist_song
        SET sort_order = sort_order + 1
        WHERE playlist_id = p_playlist_id
          AND sort_order >= p_new_position
          AND sort_order < v_old_order;
    END IF;

    -- 更新目标歌曲的排序号
    UPDATE playlist_song
    SET sort_order = p_new_position
    WHERE playlist_id = p_playlist_id
      AND song_id = p_song_id;

END;
$$ LANGUAGE plpgsql;

-- ==================== 存储过程：批量更新排序 ====================

-- 使用方式：SELECT batch_update_sort_order(playlist_id, ARRAY[1, 2, 3, 4]);
CREATE OR REPLACE FUNCTION batch_update_sort_order(
    p_playlist_id BIGINT,
    p_song_ids BIGINT[] -- 按新顺序排列的歌曲ID数组
)
    RETURNS VOID AS
$$
BEGIN
    UPDATE playlist_song
    SET sort_order = new_order.new_position
    FROM (SELECT unnest(p_song_ids)                                  AS song_id,
                 generate_series(0, array_length(p_song_ids, 1) - 1) AS new_position) AS new_order
    WHERE playlist_song.playlist_id = p_playlist_id
      AND playlist_song.song_id = new_order.song_id;
END;
$$ LANGUAGE plpgsql;

-- ==================== 最近播放相关 ====================

-- 1. 最近播放表（用户维度聚合）
CREATE TABLE IF NOT EXISTS "user_recent_play"
(
    "id"             BIGSERIAL PRIMARY KEY,
    "user_id"        BIGINT       NOT NULL,
    "song_id"        BIGINT       NOT NULL,
    "play_time"      TIMESTAMP(3) NOT NULL,
    "play_count"     INTEGER      NOT NULL DEFAULT 1,
    "source"         VARCHAR(50)  NULL,
    "create_time"    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "update_time"    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_recent_play_user_id" FOREIGN KEY ("user_id") REFERENCES "user" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_recent_play_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE,
    CONSTRAINT "uk_user_song_recent" UNIQUE ("user_id", "song_id")
);

COMMENT ON TABLE "user_recent_play" IS '最近播放表（用户维度聚合）';
COMMENT ON COLUMN "user_recent_play"."id" IS '主键ID';
COMMENT ON COLUMN "user_recent_play"."user_id" IS '用户ID';
COMMENT ON COLUMN "user_recent_play"."song_id" IS '歌曲ID';
COMMENT ON COLUMN "user_recent_play"."play_time" IS '最近一次播放时间';
COMMENT ON COLUMN "user_recent_play"."play_count" IS '累计播放次数';
COMMENT ON COLUMN "user_recent_play"."source" IS '播放来源';
COMMENT ON COLUMN "user_recent_play"."create_time" IS '创建时间';
COMMENT ON COLUMN "user_recent_play"."update_time" IS '更新时间';

CREATE INDEX "idx_recent_play_user_time" ON "user_recent_play" ("user_id", "play_time" DESC);

-- 2. 播放历史明细表
CREATE TABLE IF NOT EXISTS "playback_history"
(
    "id"            BIGSERIAL PRIMARY KEY,
    "user_id"       BIGINT       NOT NULL,
    "history_id"    VARCHAR(32)  NOT NULL UNIQUE,
    "song_id"       BIGINT       NOT NULL,
    "play_duration" INTEGER      NOT NULL DEFAULT 0,
    "source"        VARCHAR(50)  NULL,
    "play_time"     TIMESTAMP(3) NOT NULL,
    "create_time"   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_history_user_id" FOREIGN KEY ("user_id") REFERENCES "user" ("id") ON DELETE CASCADE,
    CONSTRAINT "fk_history_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE
);

COMMENT ON TABLE "playback_history" IS '播放历史明细表';
COMMENT ON COLUMN "playback_history"."id" IS '主键ID';
COMMENT ON COLUMN "playback_history"."user_id" IS '用户ID';
COMMENT ON COLUMN "playback_history"."history_id" IS '幂等ID';
COMMENT ON COLUMN "playback_history"."song_id" IS '歌曲ID';
COMMENT ON COLUMN "playback_history"."play_duration" IS '实际播放时长（毫秒）';
COMMENT ON COLUMN "playback_history"."source" IS '播放来源';
COMMENT ON COLUMN "playback_history"."play_time" IS '播放时间';
COMMENT ON COLUMN "playback_history"."create_time" IS '创建时间';

CREATE INDEX "idx_history_user_time" ON "playback_history" ("user_id", "play_time" DESC);
CREATE INDEX "idx_history_history_id" ON "playback_history" ("history_id");

-- 3. 触发器：自动维护最近播放表
CREATE OR REPLACE FUNCTION update_user_recent_play()
    RETURNS TRIGGER AS
$$
BEGIN
    INSERT INTO user_recent_play (user_id, song_id, play_time, play_count, source)
    VALUES (NEW.user_id, NEW.song_id, NEW.play_time, 1, NEW.source)
    ON CONFLICT (user_id, song_id) DO UPDATE
        SET play_time     = EXCLUDED.play_time,
            play_count    = user_recent_play.play_count + 1,
            source        = EXCLUDED.source,
            update_time   = CURRENT_TIMESTAMP;

    -- 限制每个用户最多 500 条
    DELETE FROM user_recent_play
    WHERE id IN (
        SELECT id FROM user_recent_play
        WHERE user_id = NEW.user_id
        ORDER BY play_time DESC
        OFFSET 500
    );

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_user_recent_play
    AFTER INSERT ON playback_history
    FOR EACH ROW
    EXECUTE FUNCTION update_user_recent_play();


-- ==================== 向量存储表 ====================

-- 启用 pgvector 扩展（幂等）
CREATE EXTENSION IF NOT EXISTS vector;

-- 歌曲特征向量表
CREATE TABLE IF NOT EXISTS song_embedding
(
    "id"          BIGSERIAL PRIMARY KEY,
    "song_id"     BIGINT       NOT NULL UNIQUE,
    "embedding"   VECTOR(65),
    "model"       VARCHAR(50)   DEFAULT 'librosa_mfcc_chroma_bpm',
    "version"     INTEGER       DEFAULT 1,
    "create_time" TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fk_embedding_song_id" FOREIGN KEY ("song_id") REFERENCES "song" ("id") ON DELETE CASCADE
);

COMMENT ON TABLE "song_embedding" IS '歌曲特征向量表（用于相似度推荐）';
COMMENT ON COLUMN "song_embedding"."id" IS '主键ID';
COMMENT ON COLUMN "song_embedding"."song_id" IS '歌曲ID';
COMMENT ON COLUMN "song_embedding"."embedding" IS '特征向量（65维，基于Librosa提取）';
COMMENT ON COLUMN "song_embedding"."model" IS '生成向量的模型/算法名称';
COMMENT ON COLUMN "song_embedding"."version" IS '向量版本号，用于算法升级时重新生成';
COMMENT ON COLUMN "song_embedding"."create_time" IS '创建时间';
COMMENT ON COLUMN "song_embedding"."update_time" IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_song_embedding_vector
    ON song_embedding
    USING hnsw (embedding vector_cosine_ops);

COMMENT ON INDEX idx_song_embedding_vector IS '特征向量相似度搜索索引（HNSW/余弦距离）';

CREATE INDEX IF NOT EXISTS idx_song_embedding_song_id ON song_embedding (song_id);
CREATE INDEX IF NOT EXISTS idx_song_embedding_model ON song_embedding (model);

-- ==================== 初始数据 ====================

-- 角色
INSERT INTO "role" ("id", "code", "name", "create_time", "update_time")
VALUES (1, 'user', '普通用户', NOW(), NOW()),
       (2, 'admin', '管理员', NOW(), NOW())
ON CONFLICT DO NOTHING;

-- 管理员账户（密码: admin123，BCrypt 加密）
INSERT INTO "user" ("id", "username", "password", "nickname", "avatar_url", "status", "email", "qq_openid", "login_type", "register_time", "update_time", "last_login_time")
VALUES (1, 'admin', '$2a$10$1Jhh4m7BjlD3unv5QsakoexiTDNdQBBl5.o.zTSA.2fHLKwQ.oeK6', '系统管理员', 'avatar/admin.jpg', 'normal', 'admin@xmusic.com', NULL, 'system', '2026-04-18 14:06:12.936135', '2026-04-18 14:06:12.936135', '2026-04-18 14:06:12.936135')
ON CONFLICT DO NOTHING;

-- 管理员角色关联
INSERT INTO "user_role" ("id", "user_id", "role_id", "create_time")
VALUES (1, 1, 2, NOW())
ON CONFLICT DO NOTHING;

-- 管理员信息扩展
INSERT INTO "user_profile" ("id", "user_id", "birthday", "school", "province", "city", "district", "signature", "gender", "phone", "hobby", "create_time", "update_time")
VALUES (1, 1, NULL, NULL, NULL, NULL, NULL, '系统管理员', 0, NULL, NULL, NOW(), NOW())
ON CONFLICT DO NOTHING;

-- ==================== 歌曲标签相关 ====================

-- 歌曲标签表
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

-- 标签种子歌曲表（用于生成系统歌单）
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

COMMENT ON TABLE "tag_playlist_seed" IS '标签歌单种子歌曲表（用于生成系统歌单）';
COMMENT ON COLUMN "tag_playlist_seed"."tag_id" IS '关联标签ID';
COMMENT ON COLUMN "tag_playlist_seed"."song_id" IS '种子歌曲ID';
COMMENT ON COLUMN "tag_playlist_seed"."sort_order" IS '排序序号';

-- 插入默认标签数据
INSERT INTO "tag" ("tag", "name", "description", "song_limit", "enabled")
VALUES
    ('curated', '精选', '每日精选好音乐', 50, TRUE),
    ('pop', '流行', '热门流行歌曲', 50, TRUE),
    ('folk', '民谣', '温暖民谣之声', 50, TRUE),
    ('electronic', '电音', '电子音乐精选', 50, TRUE),
    ('chinese', '国风', '国风音乐精选', 50, TRUE)
ON CONFLICT ("tag") DO NOTHING;