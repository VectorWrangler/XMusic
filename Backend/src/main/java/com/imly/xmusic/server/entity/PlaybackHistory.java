package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 播放历史明细实体
 */
@Data
@TableName("playback_history")
public class PlaybackHistory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String historyId;
    private Long songId;
    private Integer playDuration;
    private String source;
    private LocalDateTime playTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
