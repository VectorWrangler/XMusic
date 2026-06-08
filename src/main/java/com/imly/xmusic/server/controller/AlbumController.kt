package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.service.AlbumService
import com.imly.xmusic.server.vo.AlbumDetailVO
import com.imly.xmusic.server.vo.AlbumVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/albums")
@Tag(name = "专辑接口", description = "专辑公开接口")
class AlbumController(
    private val albumService: AlbumService
) {

    @GetMapping("/new")
    @Operation(summary = "新碟上架", description = "获取最新上架的专辑列表，按创建时间倒序")
    fun getNewAlbums(
        @Parameter(description = "返回数量，默认10") @RequestParam(defaultValue = "10") limit: Int
    ): Result<List<AlbumVO>> {
        return Result.success(albumService.getNewAlbums(limit))
    }

    @GetMapping("/{id}")
    @Operation(summary = "专辑详情", description = "获取专辑详情，含歌曲列表")
    fun getAlbumDetail(
        @Parameter(description = "专辑ID") @PathVariable id: Long
    ): Result<AlbumDetailVO> {
        return Result.success(albumService.getAlbumDetail(id))
    }
}
