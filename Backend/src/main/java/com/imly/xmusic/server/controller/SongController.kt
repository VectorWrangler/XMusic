package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.service.SongService
import com.imly.xmusic.server.vo.SongLyricVO
import com.imly.xmusic.server.vo.SongVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/songs")
@Tag(name = "歌曲接口", description = "歌曲相关接口")
class SongController(
    private val songService: SongService
) {

    @GetMapping("/{id}/url")
    @Operation(summary = "获取歌曲播放链接", description = "根据歌曲ID获取歌曲播放链接")
    fun getSongUrl(@Parameter(description = "歌曲ID") @PathVariable id: Long): Result<String> {
        return Result.success(songService.getUrl(id))
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取歌曲详情", description = "根据歌曲ID获取歌曲完整信息（含歌手、专辑、封面）")
    fun getSongById(@Parameter(description = "歌曲ID") @PathVariable id: Long): Result<SongVO> {
        val song = songService.getById(id)
            ?: return Result.error(com.imly.xmusic.server.common.enums.ErrorCode.SONG_NOT_FOUND)
        val voList = songService.convertAndFill(listOf(song))
        return Result.success(voList.first())
    }

    @GetMapping("/{id}/lyric")
    @Operation(summary = "获取歌词", description = "根据歌曲ID获取歌词")
    fun getSongLyric(@Parameter(description = "歌曲ID") @PathVariable id: Long): Result<SongLyricVO> {
        return Result.success(songService.getLyric(id))
    }

    @GetMapping("/{id}/similar")
    @Operation(
        summary = "获取相似歌曲推荐",
        description = "基于音频特征向量（pgvector 余弦距离），从最相似的 5 首歌曲中随机返回 1 首"
    )
    fun getSimilarSong(@Parameter(description = "歌曲ID") @PathVariable id: Long): Result<SongVO> {
        return Result.success(songService.getSimilarSong(id))
    }
}
