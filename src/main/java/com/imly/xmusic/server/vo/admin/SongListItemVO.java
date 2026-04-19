package com.imly.xmusic.server.vo.admin;

import com.imly.xmusic.server.entity.Song;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "歌曲列表项视图对象")
public record SongListItemVO(
        @Schema(description = "歌曲ID")
        Long id,

        @Schema(description = "歌曲名称")

        String name,

        @Schema(description = "艺人名称列表")
        List<String> artistNames,

        @Schema(description = "专辑名称")
        String albumName,

        @Schema(description = "播放次数")
        Integer playCount,

        @Schema(description = "时长(毫秒)")
        Integer duration,

        @Schema(description = "创建时间")
        LocalDateTime createTime
) {
    public static SongListItemVO from(Song song, List<String> artistNames, String albumName) {
        return new SongListItemVO(
                song.getId(),
                song.getName(),
                artistNames,
                albumName,
                song.getPlayCount(),
                song.getDuration(),
                song.getCreateTime()
        );
    }
}
