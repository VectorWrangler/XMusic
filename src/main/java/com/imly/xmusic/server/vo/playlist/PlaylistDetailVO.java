package com.imly.xmusic.server.vo.playlist;

import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy;
import com.imly.xmusic.server.vo.CoverSizeVO;
import com.imly.xmusic.server.vo.SimpleUserInfoVO;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.auth.UserInfoVO;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ArraySchema;

import java.util.List;

@Schema(description = "封面信息视图对象（歌单/专辑通用）")
public record PlaylistDetailVO(
        @Schema(description = "ID", example = "1001")
        Long id,

        @Schema(description = "名称", example = "我喜欢的音乐")
        String name,

        @Schema(description = "封面URL", example = "https://cdn.xmusic.com/covers/album/1001.jpg")
        String cover,

        @Schema(description = "不同分辨率封面")
        CoverSizeVO coverSize,

        @Schema(description = "描述", example = "这是我收藏的经典歌曲")
        String description,

        @Schema(description = "创建者信息")
        SimpleUserInfoVO creator,

        @Schema(description = "包含的项目数量", example = "50")
        Long count,

        @ArraySchema(schema = @Schema(implementation = String.class))
        @Schema(description = "标签列表", example = "[\"华语\", \"流行\", \"经典\"]")
        List<String> tags,

        @Schema(description = "创建者用户ID", example = "1001")
        Long userId,

        @Schema(description = "隐私设置：0公开 1仅自己 2仅粉丝", example = "0", allowableValues = {"0", "1", "2"})
        PlaylistPrivacy privacy,

        @Schema(description = "播放次数", example = "9999")
        Long playCount,

        @Schema(description = "当前用户是否已点赞/收藏", example = "false")
        Boolean liked,

        @Schema(description = "点赞/收藏数", example = "520")
        Long likedCount,

        @Schema(description = "评论数", example = "128")
        Long commentCount,

        @Schema(description = "分享数", example = "66")
        Long shareCount,

        @Schema(description = "创建时间戳（毫秒）", example = "1700000000000")
        Long createTime,

        @Schema(description = "更新时间戳（毫秒）", example = "1700000000000")
        Long updateTime,

        @Schema(description = "预览歌曲列表（仅显示前三首）")
        List<SongVO> tracks
) {}
