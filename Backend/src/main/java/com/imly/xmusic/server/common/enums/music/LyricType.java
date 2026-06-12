package com.imly.xmusic.server.common.enums.music;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 歌词类型枚举
 */
@Getter
@AllArgsConstructor
public enum LyricType {

    ORIGINAL("original", "原文歌词"),
    TRANSLATED("translated", "翻译歌词");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;

    public static LyricType fromCode(String code) {
        for (LyricType type : LyricType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return ORIGINAL;
    }
}
