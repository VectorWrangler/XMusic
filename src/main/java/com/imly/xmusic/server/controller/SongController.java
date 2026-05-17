package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.vo.SongLyricVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/songs")
@Tag(name = "歌曲接口", description = "歌曲相关接口")
public class SongController {

    private final SongService songService;

    @GetMapping("/{id}/url")
    @Operation(summary = "获取歌曲播放链接", description = "根据歌曲ID获取歌曲播放链接")
    public Result<String> getSongUrl(@Parameter(description = "歌曲ID") @PathVariable Long id) {
        return Result.success(songService.getUrl(id));
    }

    @GetMapping("/{id}/lyric")
    @Operation(summary = "获取歌词", description = "根据歌曲ID获取歌词")
    public Result<SongLyricVO> getSongLyric(@Parameter(description = "歌曲ID") @PathVariable Long id) {
        return Result.success(songService.getLyric(id));
    }
}
