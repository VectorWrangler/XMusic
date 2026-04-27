package com.imly.xmusic.server.common.enums.music;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 歌单隐私设置枚举
 */
@Getter
@AllArgsConstructor
public enum PlaylistPrivacy {

    PUBLIC(0, "公开"),
    PRIVATE(1, "仅自己可见"),
    FOLLOWERS_ONLY(2, "仅粉丝可见");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    public static PlaylistPrivacy fromCode(Integer code) {
        for (PlaylistPrivacy privacy : PlaylistPrivacy.values()) {
            if (privacy.code.equals(code)) {
                return privacy;
            }
        }
        return PUBLIC;
    }
}
