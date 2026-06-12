package com.imly.xmusic.server.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 图片尺寸配置（网易云风格）
 * s: 小图 128x128 - 列表页、头像
 * m: 中图 256x256 - 歌单封面、专辑封面
 * l: 大图 512x512 - 详情页、播放页
 * xl: 超大图 1024x1024 - 全屏展示、高清下载
 */
@Getter
@RequiredArgsConstructor
public enum ImageSize {

    S("s", 128, "小图"),
    M("m", 256, "中图"),
    L("l", 512, "大图"),
    XL("xl", 1024, "超大图"),
    ORIGINAL("original", 0, "原图");

    private final String code;
    private final int size;
    private final String description;

    public boolean isResizeNeeded() {
        return this != ORIGINAL;
    }

    public static ImageSize fromCode(String code) {
        for (ImageSize imageSize : values()) {
            if (imageSize.code.equals(code)) {
                return imageSize;
            }
        }
        return ORIGINAL;
    }
}
