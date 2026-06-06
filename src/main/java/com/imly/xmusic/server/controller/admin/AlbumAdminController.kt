package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.result.PageResult
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.admin.AlbumCreateDTO
import com.imly.xmusic.server.dto.admin.AlbumQueryDTO
import com.imly.xmusic.server.dto.admin.AlbumUpdateDTO
import com.imly.xmusic.server.service.AlbumService
import com.imly.xmusic.server.vo.admin.AlbumAdminVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/admin/albums")
@Tag(name = "专辑管理")
class AlbumAdminController(
    private val albumService: AlbumService
) {

    @PostMapping
    @Operation(summary = "创建专辑")
    fun createAlbum(@Valid @RequestBody dto: AlbumCreateDTO): Result<AlbumAdminVO> {
        return Result.success(albumService.createAlbum(dto))
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取专辑详情")
    fun getAlbum(@PathVariable id: Long): Result<AlbumAdminVO> {
        return Result.success(albumService.getAlbum(id))
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新专辑")
    fun updateAlbum(@PathVariable id: Long, @Valid @RequestBody dto: AlbumUpdateDTO): Result<AlbumAdminVO> {
        return Result.success(albumService.updateAlbum(id, dto))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除专辑")
    fun deleteAlbum(@PathVariable id: Long): Result<Unit> {
        albumService.deleteAlbum(id)
        return Result.success(Unit)
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除专辑")
    fun batchDeleteAlbums(@RequestBody ids: List<Long>): Result<Unit> {
        ids.forEach { albumService.deleteAlbum(it) }
        return Result.success(Unit)
    }

    @GetMapping
    @Operation(summary = "查询专辑（分页）")
    fun pageQuery(@Valid dto: AlbumQueryDTO): Result<PageResult<AlbumAdminVO>> {
        return Result.success(albumService.pageQuery(dto))
    }
}
