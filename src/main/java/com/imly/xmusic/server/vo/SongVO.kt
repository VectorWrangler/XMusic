package com.imly.xmusic.server.vo

import com.imly.xmusic.server.dto.IdNameDTO
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "歌曲")
data class SongVO(
    @field:Schema(description = "歌曲ID")
    var id: Long? = null,

    @field:Schema(description = "歌曲名称")
    var name: String? = null,

    @field:Schema(description = "歌手")
    var artists: List<IdNameDTO>? = null,

    @field:Schema(description = "专辑")
    var album: IdNameDTO? = null,

    @field:Schema(description = "封面URL")
    var cover: String? = null,

    @field:Schema(description = "多尺寸封面URL")
    var coverSize: ImageSizeVO? = null,

    @field:Schema(description = "时长（秒）")
    var duration: Int? = null,

    @field:Schema(description = "原曲类型: 0-未知, 1-原曲, 2-翻唱")
    var originCoverType: Int? = null,

    @field:Schema(description = "版权状态: 1-VIP歌曲, 4-购买专辑, 8-非会员可播放低音质")
    var free: Int? = null,

    @field:Schema(description = "MV ID")
    var mv: Long? = null,

    @field:Schema(description = "是否为云盘歌曲")
    var isCloud: Boolean? = null,

    @field:Schema(description = "文件大小（字节）")
    var size: Long? = null,

    @field:Schema(description = "创建时间")
    var createTime: Long? = null,

    @field:Schema(description = "更新时间")
    var updateTime: Long? = null,

    @field:Schema(description = "播放量")
    var playCount: Long? = null
)
