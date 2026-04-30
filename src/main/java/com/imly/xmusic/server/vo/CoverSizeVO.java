package com.imly.xmusic.server.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "封面尺寸视图对象")
public record CoverSizeVO(
        @Schema(description = "小图URL", example = "https://cdn.xmusic.com/covers/album/1001_small.jpg")
        String small,

        @Schema(description = "中图URL", example = "https://cdn.xmusic.com/covers/album/1001_medium.jpg")
        String medium,

        @Schema(description = "大图URL", example = "https://cdn.xmusic.com/covers/album/1001_large.jpg")
        String large,

        @Schema(description = "原图URL", example = "https://cdn.xmusic.com/covers/album/1001_original.jpg")
        String original
) {}
