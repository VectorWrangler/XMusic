package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.result.PageResult
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.admin.SongCreateDTO
import com.imly.xmusic.server.dto.admin.SongQueryDTO
import com.imly.xmusic.server.dto.admin.SongUpdateDTO
import com.imly.xmusic.server.service.SongService
import com.imly.xmusic.server.vo.admin.SongAdminVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/admin/songs")
@Tag(name = "歌曲管理")
class SongAdminController(
    private val songService: SongService
) {

    @PostMapping
    @Operation(summary = "创建歌曲")
    fun createSong(@Valid @RequestBody dto: SongCreateDTO): Result<SongAdminVO> {
        return Result.success(songService.createSong(dto))
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取歌曲详情")
    fun getSong(@PathVariable id: Long): Result<SongAdminVO> {
        return Result.success(songService.getSong(id))
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新歌曲")
    fun updateSong(@PathVariable id: Long, @Valid @RequestBody dto: SongUpdateDTO): Result<SongAdminVO> {
        return Result.success(songService.updateSong(id, dto))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除歌曲")
    fun deleteSong(@PathVariable id: Long): Result<Unit> {
        songService.deleteSong(id)
        return Result.success(Unit)
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除歌曲")
    fun batchDeleteSongs(@RequestBody ids: List<Long>): Result<Unit> {
        ids.forEach { songService.deleteSong(it) }
        return Result.success(Unit)
    }

    @GetMapping
    @Operation(summary = "查询")
    fun pageQuery(@Valid dto: SongQueryDTO): Result<PageResult<SongAdminVO>> {
        return Result.success(songService.pageQuery(dto))
    }
}
