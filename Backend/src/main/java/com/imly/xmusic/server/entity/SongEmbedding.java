package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌曲特征向量实体（pgvector）
 */
@Data
@TableName("song_embedding")
public class SongEmbedding implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long songId;

    /** 65 维特征向量（pgvector 类型，由 pgvector JDBC 适配器处理） */
    private String embedding;

    /** 模型名称 */
    private String model;

    /** 向量版本号 */
    private Integer version;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
