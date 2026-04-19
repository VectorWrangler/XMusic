package com.imly.xmusic.server.vo.admin;

import com.imly.xmusic.server.entity.Album;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "专辑简单视图对象")
public record AlbumSimpleVO(
        @Schema(description = "专辑ID")
        Long id,

        @Schema(description = "专辑名称")
        String name,

        @Schema(description = "专辑封面")
        String coverUrl

) {

    public static AlbumSimpleVO from(Album album) {
        return new AlbumSimpleVO(
                album.getId(),
                album.getName(),
                album.getCoverUrl()
        );
    }

}
