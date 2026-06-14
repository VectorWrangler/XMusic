package com.imly.xmusic.server.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 歌单类型枚举
 */
@Getter
@AllArgsConstructor
public enum PlaylistType {

    /**
     * 普通歌单
     */
    NORMAL("NORMAL", "普通歌单"),

    /**
     * 喜欢歌单
     */
    FAVORITE("FAVORITE", "我喜欢"),

    /**
     * 最近播放
     */
    RECENT("RECENT", "最近播放"),

    /**
     * 系统歌单（自动生成）
     */
    SYSTEM("SYSTEM", "系统歌单");

    @EnumValue  // MyBatis Plus 存储到数据库的值
    @JsonValue  // JSON 序列化时的值
    private final String code;

    private final String desc;

    public static PlaylistType fromCode(String code) {
        for (PlaylistType type : PlaylistType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return NORMAL;
    }
}
