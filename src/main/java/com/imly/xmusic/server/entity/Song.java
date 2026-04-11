package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("song")
public class Song implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    /** 所属专辑ID，可为空 */
    private Long albumId;

    private String audioUrl;

    /** 单位：KB */
    private Integer fileSize;

    /** 单位：毫秒 */
    private Integer duration;

    private String lyric;

    /** 单位：关联MV ID，0表示无 */
    private Long mv;

    private Integer playCount;

    private LocalDateTime createTime;

}
