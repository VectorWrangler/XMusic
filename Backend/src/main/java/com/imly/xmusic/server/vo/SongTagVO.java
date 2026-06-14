package com.imly.xmusic.server.vo;

import lombok.Data;
import java.util.List;

@Data
public class SongTagVO {
    private Long id;
    private String tag;
    private String name;
    private String description;
    private Integer songLimit;
    private Boolean enabled;
    private Long createTime;
    private Long updateTime;
    private List<Long> seedSongIds;
}
