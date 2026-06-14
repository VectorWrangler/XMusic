package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌单表
 */
@Data
@TableName("playlist")
public class Playlist implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 歌单ID（主键）
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 创建用户ID
     */
    private Long userId;

    // 显式声明 getter，供 Kotlin 编译器可见（Lombok @Data 生成的 getter Kotlin 无法识别）
    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    /**
     * 歌单名称
     */
    private String name;

    /**
     * 歌单类型: NORMAL(普通)/FAVORITE(喜欢)/RECENT(最近播放)
     */
    private PlaylistType type;

    /**
     * 系统歌单风格标签：curated(精选)/pop(流行)/folk(民谣)/electronic(电音)/chinese(国风)
     */
    private String tag;

    /**
     * 歌单封面URL(原图)
     */
    private String coverUrl;

    /**
     * 歌单描述
     */
    private String description;

    /**
     * 歌曲数量
     */
    private Long songCount;

    /**
     * 歌单播放次数
     */
    private Long playCount;

    /**
     * 隐私政策
     */
    private PlaylistPrivacy privacy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}