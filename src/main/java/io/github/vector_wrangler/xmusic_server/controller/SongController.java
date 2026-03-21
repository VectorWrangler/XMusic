package io.github.vector_wrangler.xmusic_server.controller;

import io.github.vector_wrangler.xmusic_server.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/song")
@Tag(name = "歌曲接口", description = "歌曲相关接口")
public class SongController {

    @GetMapping("/{id}/url")
    @Operation(summary = "获取歌曲播放链接", description = "根据歌曲ID获取歌曲播放链接")
    public Result<Map<String, Object>> getSongUrl(@Parameter(description = "歌曲ID") @PathVariable Long id) {
        return null;
    }
}
