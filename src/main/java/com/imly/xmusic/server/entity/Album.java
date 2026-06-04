package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 专辑实体
 */
@Data
@TableName("album")
public class Album implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String coverUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 显式声明 getter，供 Kotlin 编译器可见（Lombok @Data 生成的 getter Kotlin 无法识别）
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCoverUrl() { return coverUrl; }
}
