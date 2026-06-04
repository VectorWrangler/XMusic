package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.enums.PlaylistType
import com.imly.xmusic.server.dto.playlist.CreatePlaylistDTO
import com.imly.xmusic.server.service.PlaylistService
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/playlist")
@Tag(name = "歌单接口", description = "歌单相关接口")
class PlaylistController(
    private val playlistService: PlaylistService
) : BaseController() {

    @PostMapping("/add")
    @Operation(summary = "创建歌单")
    fun createPlaylist(@RequestBody createPlaylistDTO: CreatePlaylistDTO): Result<Unit> {
        playlistService.createPlaylist(
            createPlaylistDTO,
            PlaylistType.NORMAL,
            requiredUserId
        )

        return Result.success(Unit)
    }

    @GetMapping
    @Operation(summary = "查看歌单详情")
    fun playlistDetail(@RequestParam id: Long): Result<PlaylistDetailVO> {
        return Result.success(
            playlistService.getPlaylistDetail(id, requiredUserId)
        )
    }

    @GetMapping("/songs/ids")
    @Operation(summary = "获取歌曲ID列表")
    fun getSongIds(): Result<List<Long>> {
        return Result.success(playlistService.getIds(requiredUserId))
    }
}