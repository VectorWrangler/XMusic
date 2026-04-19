package com.imly.xmusic.server.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("album_artist")
public class AlbumArtist implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long albumId;

    private Long artistId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

}
