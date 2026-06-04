package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.PageResult
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.PageDTO
import com.imly.xmusic.server.service.LikeService
import com.imly.xmusic.server.vo.SongVO
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/like")
@Tag(name = "喜欢接口", description = "返回用户喜欢/收藏的各类数据")
class LikeController(
    private val likeService: LikeService
) : BaseController() {

    @PostMapping("/{songId}")
    @Operation(summary = "喜欢歌曲")
    fun like(@PathVariable songId: Long): Result<Unit> {
        likeService.like(requiredUserId, songId)
        return Result.success(Unit)
    }

    @PostMapping("/{songId}/cancel")
    @Operation(summary = "取消喜欢歌曲")
    fun cancel(@PathVariable songId: Long): Result<Unit> {
        likeService.unlike(requiredUserId, songId)
        return Result.success(Unit)
    }

    @GetMapping("/{songId}/status")
    @Operation(summary = "查询是否喜欢")
    fun isLiked(@PathVariable songId: Long): Result<Boolean> {
        return Result.success(likeService.isLiked(requiredUserId, songId))
    }

    @GetMapping("/detail")
    @Operation(summary = "用户喜欢的歌曲歌单详情")
    fun getDetail(): Result<PlaylistDetailVO> {
        return Result.success(likeService.getDetail(requiredUserId))
    }

    @GetMapping("/songs")
    @Operation(summary = "获取用户喜欢的歌曲列表")
    fun getLikedSongs(@Valid pageDTO: PageDTO): Result<PageResult<SongVO>> {
        return Result.success(likeService.getLikedSong(requiredUserId, pageDTO))
    }

    @GetMapping("/songs/ids")
    @Operation(summary = "获取用户喜欢的歌曲ID列表")
    fun getSongIds(): Result<List<Long>> {
        return Result.success(likeService.getIds(requiredUserId))
    }
}
