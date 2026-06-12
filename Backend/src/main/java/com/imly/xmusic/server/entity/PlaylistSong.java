package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌单歌曲关联表
 */
@Data
@TableName("playlist_song")
public class PlaylistSong implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 歌单ID
     */
    @TableId
    private Long playlistId;

    /**
     * 歌曲ID
     */
    private Long songId;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 添加时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
