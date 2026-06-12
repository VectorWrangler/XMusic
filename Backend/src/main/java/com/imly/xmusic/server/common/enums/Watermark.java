package com.imly.xmusic.server.common.enums;

import net.coobird.thumbnailator.geometry.Positions;

public enum Watermark {
    // 爱心水印（歌单封面）
    HEART("heart.png", 0.85f, Positions.CENTER);

    public final String fileName;
    public final float opacity;     // 透明度
    public final Positions position; // 位置

    Watermark(String fileName, float opacity, Positions position) {
        this.fileName = fileName;
        this.opacity = opacity;
        this.position = position;
    }
}
