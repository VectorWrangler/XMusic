# CREATE DATABASE IF NOT EXISTS x_music
#     DEFAULT CHARACTER SET utf8mb4
#     COLLATE utf8mb4_unicode_ci;
# USE x_music;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user`
(
    `id`              INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户唯一ID',
    `username`        VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名（登录用）',
    `password`        VARCHAR(100)           DEFAULT NULL COMMENT '密码（建议存储加密后的密文）',
    `nickname`        VARCHAR(50)            DEFAULT NULL COMMENT '用户昵称',
    `avatar_url`      VARCHAR(255)           DEFAULT NULL COMMENT '用户头像URL',
    `status`          ENUM ('normal', 'disabled', 'banned', 'cancelled')
                                             DEFAULT 'normal' COMMENT '用户状态：normal-正常，disabled-禁用，banned-封禁，cancelled-注销',
    `role`            ENUM ('user', 'admin') DEFAULT 'user' COMMENT '用户角色：普通用户/管理员',
    `email`           VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱（登录/找回密码）',
    `qq_openid`       VARCHAR(100)           DEFAULT NULL COMMENT 'QQ开放ID',
    `login_type`      ENUM ('system','qq')   DEFAULT 'system' COMMENT '登录类型：系统/QQ',
    `register_time`   DATETIME               DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time`     DATETIME               DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '信息更新时间',
    `last_login_time` DATETIME               DEFAULT NULL COMMENT '最后登录时间',
    `ban_reason`      VARCHAR(255)           DEFAULT NULL COMMENT '封禁/注销原因（可选）',
    `ban_end_time`    DATETIME               DEFAULT NULL COMMENT '封禁结束时间（永久封禁则为NULL）'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT = '用户信息表';

--

-- 2. 用户信息表
# CREATE TABLE IF NOT EXISTS `user_profile`
# (
#     `id`          INT AUTO_INCREMENT PRIMARY KEY COMMENT '资料ID',
#     `user_id`     INT NOT NULL COMMENT '关联用户ID',
#     `birthday`    DATE         DEFAULT NULL COMMENT '生日',
#     `school`      VARCHAR(60)  DEFAULT NULL COMMENT '学校/院校',
#     `province`    VARCHAR(20)  DEFAULT NULL COMMENT '省份（如广东省）',
#     `city`        VARCHAR(20)  DEFAULT NULL COMMENT '城市（如深圳市）',
#     `district`    VARCHAR(20)  DEFAULT NULL COMMENT '区县（如南山区）',
#     `signature`   VARCHAR(255) DEFAULT NULL COMMENT '个性签名',
#     `gender`      TINYINT      DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
#     `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号（可选）',
#     `hobby`       VARCHAR(255) DEFAULT NULL COMMENT '兴趣爱好（逗号分隔，如：听歌,跑步,看书）',
#     `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
#     `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
#     -- 外键约束（保证数据一致性）
#     CONSTRAINT `fk_profile_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
#     -- 唯一索引：一个用户只能有一条资料
#     UNIQUE INDEX `idx_user_id` (`user_id`)
# ) ENGINE = InnoDB
#   DEFAULT CHARSET = utf8mb4 COMMENT = '用户个人资料扩展表';
