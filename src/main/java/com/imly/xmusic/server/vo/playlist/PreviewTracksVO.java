package com.imly.xmusic.server.vo.playlist;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "预览歌曲视图对象")
public record PreviewTracksVO(
        @Schema(description = "第一首歌名", example = "七里香")
        String first,

        @Schema(description = "第二首歌名", example = "晴天")
        String second
) {}
