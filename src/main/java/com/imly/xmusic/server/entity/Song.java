package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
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

    // 歌词相关
    private String lyricKey;
    private String lyricFormat;
    private String lyricText;

    /**
     * 全文搜索向量字段，由数据库触发器自动生成
     * 应用层不插入、不更新
     */
    @TableField(value = "lyric_fts",
            insertStrategy = FieldStrategy.NEVER,
            updateStrategy = FieldStrategy.NEVER)
    private String lyricFts;

    private Long mv;
    private Integer playCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}