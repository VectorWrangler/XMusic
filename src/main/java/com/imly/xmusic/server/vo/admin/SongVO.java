package com.imly.xmusic.server.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "歌曲响应VO")
public class SongVO {

        @Schema(description = "歌曲ID")
        private Long id;

        @Schema(description = "歌曲名称")
        private String name;

        @Schema(description = "所属专辑ID")
        private Long albumId;

        @Schema(description = "所属专辑名称")
        private String albumName;

        @Schema(description = "艺人列表")
        private List<ArtistSimpleVO> artists;

        @Schema(description = "音频文件URL")
        private String audioUrl;

        @Schema(description = "文件大小(KB)")
        private Integer fileSize;

        @Schema(description = "歌曲时长(毫秒)")
        private Integer duration;

        @Schema(description = "歌词URL")
        private String lyricUrl;

        @Schema(description = "歌词格式")
        private String lyricFormat;

        @Schema(description = "歌词文本")
        private String lyricText;

        @Schema(description = "关联MV ID")
        private Long mv;

        @Schema(description = "播放次数")
        private Integer playCount;

        @Schema(description = "创建时间")
        private LocalDateTime createTime;

        @Schema(description = "更新时间")
        private LocalDateTime updateTime;
}