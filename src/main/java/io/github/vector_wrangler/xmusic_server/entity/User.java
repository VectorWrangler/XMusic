package io.github.vector_wrangler.xmusic_server.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.vector_wrangler.xmusic_server.common.enums.user.LoginTypeEnum;
import io.github.vector_wrangler.xmusic_server.common.enums.user.UserRoleEnum;
import io.github.vector_wrangler.xmusic_server.common.enums.user.UserStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    /**
     * 用户唯一ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名（登录用）
     */
    private String username;

    /**
     * 密码（加密存储）
     */
    private String password;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户头像URL
     */
    private String avatarUrl;

    /**
     * 用户状态（normal-正常，disabled-禁用，banned-封禁，cancelled-注销）
     */
    private UserStatusEnum status;

    /**
     * 用户角色（user-普通用户，admin-管理员）
     */
    private UserRoleEnum role;

    /**
     * 邮箱（登录/找回密码）
     */
    private String email;

    /**
     * QQ开放ID
     */
    private String qqOpenid;

    /**
     * 登录类型（system-系统账号，qq-QQ登录）
     */
    private LoginTypeEnum loginType;

    /**
     * 注册时间
     */
    private LocalDateTime registerTime;

    /**
     * 信息更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 封禁原因
     */
    private String banReason;

    /**
     * 封禁结束时间（永久封禁为NULL）
     */
    private LocalDateTime banEndTime;
}
