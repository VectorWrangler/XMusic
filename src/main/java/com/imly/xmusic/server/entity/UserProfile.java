package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user_profile")
public class UserProfile  implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private LocalDate birthday;

    private String school;

    private String province;

    private String city;

    private String district;

    private String signature;

    private Short gender;

    private String phone;

    private String hobby;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
