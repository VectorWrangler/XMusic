package com.imly.xmusic.server.vo.admin;

import com.imly.xmusic.server.entity.Artist;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "艺人简单视图对象")
public record ArtistSimpleVO(
        @Schema(description = "艺人ID")
        Long id,

        @Schema(description = "艺人名称")
        String name,

        @Schema(description = "艺人头像")
        String avatarUrl
) {

    public static ArtistSimpleVO from(Artist artist) {
        return new ArtistSimpleVO(
                artist.getId(),
                artist.getName(),
                artist.getAvatarUrl()
        );
    }

    public static List<ArtistSimpleVO> from(List<Artist> artists) {
        return artists.stream()
                .map(ArtistSimpleVO::from)
                .toList();
    }

}
