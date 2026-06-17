package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.enums.ErrorCode
import com.imly.xmusic.server.common.enums.PlaylistType
import com.imly.xmusic.server.common.exception.BusinessException
import com.imly.xmusic.server.common.result.PageResult
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.PageDTO
import com.imly.xmusic.server.dto.playlist.AddSongsToPlaylistDTO
import com.imly.xmusic.server.dto.playlist.CreatePlaylistDTO
import com.imly.xmusic.server.service.PlaylistService
import com.imly.xmusic.server.vo.SongVO
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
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

    @GetMapping("/detail")
    @Operation(summary = "查看歌单详情")
    fun playlistDetail(@RequestParam id: Long): Result<PlaylistDetailVO> {
        return Result.success(
            playlistService.getPlaylistDetail(id, requiredUserId)
        )
    }

    @PostMapping("/{id}/songs")
    @Operation(summary = "添加歌曲到歌单")
    fun addSongsToPlaylist(
        @PathVariable @Parameter(description = "歌单ID") id: Long,
        @RequestBody @Valid dto: AddSongsToPlaylistDTO
    ): Result<Unit> {
        checkPlaylistOwnership(id)
        playlistService.addSongsToPlaylist(id, dto.songIds)
        return Result.success(Unit)
    }

    @GetMapping("/{id}/songs")
    @Operation(summary = "获取歌单歌曲（分页）")
    fun getSongs(@Valid pageDTO: PageDTO, @PathVariable id: Long): Result<PageResult<SongVO?>?> {
        return Result.success(playlistService.getPlaylistSongs(id, pageDTO))
    }

    @GetMapping("/{id}/songs/ids")
    @Operation(summary = "获取用户喜欢的歌曲ID列表")
    fun getSongIds(@PathVariable id: Long): Result<List<Long>> {
        return Result.success(playlistService.getIds(id))
    }

    @DeleteMapping("/{id}/songs")
    @Operation(summary = "从歌单移除歌曲")
    fun removeSongsFromPlaylist(
        @PathVariable @Parameter(description = "歌单ID") id: Long,
        @RequestBody @Valid dto: AddSongsToPlaylistDTO
    ): Result<Unit> {
        checkPlaylistOwnership(id)
        playlistService.removeSongsFromPlaylist(id, dto.songIds)
        return Result.success(Unit)
    }



    /**
     * 校验当前用户是歌单所有者或管理员，否则抛出权限异常
     */
    private fun checkPlaylistOwnership(playlistId: Long) {
        val playlist = playlistService.getById(playlistId)
            ?: throw BusinessException(ErrorCode.PLAYLIST_NOT_FOUND)

        val currentUser = requiredUser
        val isOwner = playlist.userId == currentUser.id
        val isAdmin = currentUser.authorities.any { it.authority == "ROLE_ADMIN" }

        if (!isOwner && !isAdmin) {
            throw BusinessException(ErrorCode.PERMISSION_ERROR, "无权操作此歌单")
        }
    }
}