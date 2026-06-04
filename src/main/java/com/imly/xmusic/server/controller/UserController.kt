package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.service.PlaylistService
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/user")
@Tag(name = "用户接口", description = "处理用户数据")
class UserController(
    private val playlistService: PlaylistService
) : BaseController() {

    @GetMapping("/playlist")
    @Operation(summary = "获取用户创建的歌单", description = "登录后获取当前用户创建的普通歌单列表")
    fun getUserPlaylists(): Result<List<PlaylistDetailVO>> {
        return Result.success(playlistService.getUserPlaylistDetails(getRequiredUserId()))
    }
}