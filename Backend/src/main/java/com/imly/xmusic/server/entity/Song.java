package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌曲实体
 */
@Data
@TableName("song")
public class Song implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Long albumId;
    private String audioKey;
    private Integer fileSize;

    /** 歌曲时长，毫秒 */
    private Integer duration;

    /** 关联MV ID（0表示无MV） */
    private Long mv;

    /** 播放次数 */
    private Integer playCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}