package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌曲标签表
 */
@Data
@TableName("tag")
public class SongTag implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 标签标识：curated(精选)/pop(流行)/folk(民谣)/electronic(电音)/chinese(国风) */
    private String tag;

    /** 标签显示名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 歌曲数量上限 */
    private Integer songLimit;

    /** 是否启用 */
    private Boolean enabled;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
