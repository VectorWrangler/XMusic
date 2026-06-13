package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.imly.xmusic.server.common.enums.music.LyricFormat;
import com.imly.xmusic.server.common.enums.music.LyricType;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌曲歌词实体
 */
@Data
@TableName("lyric")
public class Lyric implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 歌曲ID */
    private Long songId;

    /** 歌词类型: original(原文)/translated(翻译) */
    private LyricType type;

    /** 歌词格式: lrc/yrc/txt */
    private LyricFormat format;

    /** 歌词文件 S3 Key */
    private String lyricKey;

    /** 原始格式歌词（带时间戳），从 S3 读取，不存入数据库 */
    @TableField(exist = false)
    private String content;

    /** 纯文本歌词（用于全文搜索，存入数据库） */
    private String contentText;

    /**
     * 全文搜索向量字段，由数据库触发器自动生成
     * 应用层不插入、不更新
     */
    @TableField(value = "content_fts",
            insertStrategy = FieldStrategy.NEVER,
            updateStrategy = FieldStrategy.NEVER)
    private String contentFts;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}