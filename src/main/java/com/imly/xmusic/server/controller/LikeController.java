package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.common.result.R;
import com.imly.xmusic.server.service.LikeService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/like")
@Tag(name="喜欢接口",description = "返回用户喜欢/收藏的各类数据")
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/{songId}")
    @Operation(summary = "喜欢歌曲")
    public R<Void> like(@PathVariable Long songId) {
        likeService.like(songId);
        return R.success();
    }

    @PostMapping("/{songId}/cancel")
    @Operation(summary = "取消喜欢歌曲")
    public R<Void> cancel(@PathVariable Long songId) {
        likeService.unlike(songId);
        return R.success();
    }

    @GetMapping("/{songId}/status")
    @Operation(summary = "查询是否喜欢")
    public R<Boolean> isLiked(@PathVariable Long songId) {
        return R.success(likeService.isLiked(songId));
    }

    @GetMapping("/detail")
    @Operation(summary = "用户喜欢的歌曲歌单详情")
    public R<PlaylistDetailVO> getDetail() {
        return R.success(likeService.getDetail());
    }

    @GetMapping("/songs")
    @Operation(summary = "获取用户喜欢的歌曲列表")
    public R<PageResult<SongVO>> getLikedSongs(@Valid PageDTO pageDTO) {
        return R.success(likeService.getLikedSong(pageDTO));
    }

}
