package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.imly.xmusic.server.common.enums.role.RoleCode;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("role")
public class Role implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private RoleCode code;

    private String name;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 显式声明 getter/setter，供 Kotlin 编译器可见（Lombok @Data 生成的 getter Kotlin 无法识别）
    public Long getId() { return id; }
    public String getName() { return name; }
    public RoleCode getCode() { return code; }
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCode(RoleCode code) { this.code = code; }
}
