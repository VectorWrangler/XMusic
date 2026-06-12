package com.imly.xmusic.server.common.enums.music;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 歌词格式枚举
 */
@Getter
@AllArgsConstructor
public enum LyricFormat {

    LRC("lrc", "LRC格式"),
    YRC("yrc", "YRC格式"),
    TXT("txt", "纯文本格式");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;

    public static LyricFormat fromCode(String code) {
        for (LyricFormat format : LyricFormat.values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        return LRC;
    }
}
