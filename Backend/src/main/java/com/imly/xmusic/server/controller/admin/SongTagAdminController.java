package com.imly.xmusic.server.controller.admin;

import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.dto.SongTagCreateDTO;
import com.imly.xmusic.server.dto.SongTagUpdateDTO;
import com.imly.xmusic.server.service.SongTagAdminService;
import com.imly.xmusic.server.vo.SongTagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/tags")
@Tag(name = "歌曲标签管理")
public class SongTagAdminController {

    private final SongTagAdminService songTagAdminService;

    public SongTagAdminController(SongTagAdminService songTagAdminService) {
        this.songTagAdminService = songTagAdminService;
    }

    @GetMapping
    @Operation(summary = "获取所有标签")
    public Result<List<SongTagVO>> getAll() {
        return Result.success(songTagAdminService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取标签详情")
    public Result<SongTagVO> getById(@PathVariable Long id) {
        return Result.success(songTagAdminService.getById(id));
    }

    @PostMapping
    @Operation(summary = "创建标签")
    public Result<SongTagVO> create(@Valid @RequestBody SongTagCreateDTO dto) {
        return Result.success(songTagAdminService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新标签")
    public Result<SongTagVO> update(@PathVariable Long id, @Valid @RequestBody SongTagUpdateDTO dto) {
        return Result.success(songTagAdminService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除标签")
    public Result<Void> delete(@PathVariable Long id) {
        songTagAdminService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除标签")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        ids.forEach(songTagAdminService::delete);
        return Result.success();
    }
}
