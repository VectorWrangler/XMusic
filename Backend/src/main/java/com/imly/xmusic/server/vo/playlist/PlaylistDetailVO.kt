package com.imly.xmusic.server.vo.playlist

import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy
import com.imly.xmusic.server.vo.ImageSizeVO
import com.imly.xmusic.server.vo.SimpleUserInfoVO
import com.imly.xmusic.server.vo.SongVO
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "封面信息视图对象（歌单/专辑通用）")
data class PlaylistDetailVO(
    @field:Schema(description = "ID", example = "1001")
    val id: Long? = null,

    @field:Schema(description = "名称", example = "我喜欢的音乐")
    val name: String? = null,

    @field:Schema(description = "封面URL", example = "https://cdn.xmusic.com/covers/album/1001.jpg")
    val cover: String? = null,

    @field:Schema(description = "不同分辨率封面")
    val coverSize: ImageSizeVO? = null,

    @field:Schema(description = "描述", example = "这是我收藏的经典歌曲")
    val description: String? = null,

    @field:Schema(description = "创建者信息")
    val creator: SimpleUserInfoVO? = null,

    @field:Schema(description = "包含的项目数量", example = "50")
    val count: Long? = null,

    @field:ArraySchema(schema = Schema(implementation = String::class))
    @field:Schema(description = "标签列表", example = "[\"华语\", \"流行\", \"经典\"]")
    val tags: List<String>? = null,

    @field:Schema(description = "创建者用户ID", example = "1001")
    val userId: Long? = null,

    @field:Schema(description = "隐私设置：0公开 1仅自己 2仅粉丝", example = "0", allowableValues = ["0", "1", "2"])
    val privacy: PlaylistPrivacy? = null,

    @field:Schema(description = "播放次数", example = "9999")
    val playCount: Long? = null,

    @field:Schema(description = "当前用户是否已点赞/收藏", example = "false")
    val liked: Boolean? = null,

    @field:Schema(description = "点赞/收藏数", example = "520")
    val likedCount: Long? = null,

    @field:Schema(description = "评论数", example = "128")
    val commentCount: Long? = null,

    @field:Schema(description = "分享数", example = "66")
    val shareCount: Long? = null,

    @field:Schema(description = "创建时间戳（毫秒）", example = "1700000000000")
    val createTime: Long? = null,

    @field:Schema(description = "更新时间戳（毫秒）", example = "1700000000000")
    val updateTime: Long? = null,

    @field:Schema(description = "预览歌曲列表（仅显示前三首）")
    val tracks: List<SongVO>? = null
)
