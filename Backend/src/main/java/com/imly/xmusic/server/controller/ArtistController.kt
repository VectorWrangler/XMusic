package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.service.ArtistService
import com.imly.xmusic.server.vo.ArtistVO
import com.imly.xmusic.server.vo.SongVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/artists")
@Tag(name = "艺人接口", description = "艺人公开接口")
class ArtistController(
    private val artistService: ArtistService
) {

    @GetMapping("/top")
    @Operation(summary = "热门艺人", description = "获取热门艺人列表，按关联歌曲数降序排列")
    fun getTopArtists(
        @Parameter(description = "返回数量，默认10") @RequestParam(defaultValue = "10") limit: Int
    ): Result<List<ArtistVO>> {
        return Result.success(artistService.getTopArtists(limit))
    }

    @GetMapping("/{id}")
    @Operation(summary = "艺人详情", description = "获取单个艺人详情")
    fun getArtistDetail(
        @Parameter(description = "艺人ID") @PathVariable id: Long
    ): Result<ArtistVO> {
        return Result.success(artistService.getArtistDetail(id))
    }

    @GetMapping("/{id}/songs")
    @Operation(summary = "艺人歌曲", description = "获取艺人的所有歌曲")
    fun getArtistSongs(
        @Parameter(description = "艺人ID") @PathVariable id: Long
    ): Result<List<SongVO>> {
        return Result.success(artistService.getArtistSongs(id))
    }
}
