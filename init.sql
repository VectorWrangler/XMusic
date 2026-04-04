-- ==================== 删除表（按依赖顺序，先删子表，再删父表） ====================

DROP TABLE IF EXISTS "user_profile" CASCADE;
DROP TABLE IF EXISTS "user_role" CASCADE;
DROP TABLE IF EXISTS "role" CASCADE;
DROP TABLE IF EXISTS "user" CASCADE;

-- ==================== 重建表 ====================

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
    "code"        VARCHAR(20)  NOT NULL UNIQUE,
    "name"        VARCHAR(20)  NOT NULL,
    "create_time" TIMESTAMP    NOT NULL,
    "update_time" TIMESTAMP    NOT NULL,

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