package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.result.PageResult
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.admin.ArtistCreateDTO
import com.imly.xmusic.server.dto.admin.ArtistQueryDTO
import com.imly.xmusic.server.dto.admin.ArtistUpdateDTO
import com.imly.xmusic.server.service.ArtistService
import com.imly.xmusic.server.vo.admin.ArtistAdminVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/admin/artists")
@Tag(name = "艺人管理")
class ArtistAdminController(
    private val artistService: ArtistService
) {

    @PostMapping
    @Operation(summary = "创建艺人")
    fun createArtist(@Valid @RequestBody dto: ArtistCreateDTO): Result<ArtistAdminVO> {
        return Result.success(artistService.createArtist(dto))
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取艺人详情")
    fun getArtist(@PathVariable id: Long): Result<ArtistAdminVO> {
        return Result.success(artistService.getArtist(id))
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新艺人")
    fun updateArtist(@PathVariable id: Long, @Valid @RequestBody dto: ArtistUpdateDTO): Result<ArtistAdminVO> {
        return Result.success(artistService.updateArtist(id, dto))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除艺人")
    fun deleteArtist(@PathVariable id: Long): Result<Unit> {
        artistService.deleteArtist(id)
        return Result.success(Unit)
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除艺人")
    fun batchDeleteArtists(@RequestBody ids: List<Long>): Result<Unit> {
        ids.forEach { artistService.deleteArtist(it) }
        return Result.success(Unit)
    }

    @GetMapping
    @Operation(summary = "查询艺人（分页）")
    fun pageQuery(@Valid dto: ArtistQueryDTO): Result<PageResult<ArtistAdminVO>> {
        return Result.success(artistService.pageQuery(dto))
    }
}
