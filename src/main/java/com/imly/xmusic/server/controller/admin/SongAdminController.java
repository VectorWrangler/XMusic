package com.imly.xmusic.server.controller.admin;

import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.dto.admin.SongQueryDTO;
import com.imly.xmusic.server.dto.admin.SongUpdateDTO;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.admin.SongAdminVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/songs")
@RequiredArgsConstructor
@Tag(name = "歌曲管理")
public class SongAdminController {

    private final SongService songService;

    @PostMapping
    @Operation(summary = "创建歌曲")
    public Result<SongAdminVO> createSong(@Valid @RequestBody SongCreateDTO dto) {
        return Result.success(songService.createSong(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取歌曲详情")
    public Result<SongAdminVO> getSong(@PathVariable Long id) {
        return Result.success(songService.getSong(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新歌曲")
    public Result<SongAdminVO> updateSong(@PathVariable Long id, @Valid @RequestBody SongUpdateDTO dto) {
        return Result.success(songService.updateSong(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除歌曲")
    public Result<Void> deleteSong(@PathVariable Long id) {
        songService.deleteSong(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除歌曲")
    public Result<Void> batchDeleteSongs(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            songService.deleteSong(id);
        }
        return Result.success();
    }

    @GetMapping
    @Operation(summary = "查询")
    public Result<PageResult<SongAdminVO>> pageQuery(@Valid SongQueryDTO dto)  {
        return Result.success(songService.pageQuery(dto));
    }

}
