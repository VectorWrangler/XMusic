package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.service.LikeService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/like")
@Tag(name = "喜欢接口", description = "返回用户喜欢/收藏的各类数据")
public class LikeController extends BaseController {

    private final LikeService likeService;

    @PostMapping("/{songId}")
    @Operation(summary = "喜欢歌曲")
    public Result<Void> like(@PathVariable Long songId) {
        likeService.like(getRequiredUserId(), songId);
        return Result.success();
    }

    @PostMapping("/{songId}/cancel")
    @Operation(summary = "取消喜欢歌曲")
    public Result<Void> cancel(@PathVariable Long songId) {
        likeService.unlike(getRequiredUserId(), songId);
        return Result.success();
    }

    @GetMapping("/{songId}/status")
    @Operation(summary = "查询是否喜欢")
    public Result<Boolean> isLiked(@PathVariable Long songId) {
        var currentUserId = getRequiredUserId();
        if (currentUserId == null) {
            return Result.success(false);
        }
        return Result.success(likeService.isLiked(currentUserId, songId));
    }

    @GetMapping("/detail")
    @Operation(summary = "用户喜欢的歌曲歌单详情")
    public Result<PlaylistDetailVO> getDetail() {
        return Result.success(likeService.getDetail(getRequiredUserId()));
    }

    @GetMapping("/songs")
    @Operation(summary = "获取用户喜欢的歌曲列表")
    public Result<PageResult<SongVO>> getLikedSongs(@Valid PageDTO pageDTO) {
        return Result.success(likeService.getLikedSong(getRequiredUserId(), pageDTO));
    }

    @GetMapping("/songs/ids")
    @Operation(summary = "获取用户喜欢的歌曲ID列表")
    public Result<List<Long>> getSongIds() {
        return Result.success(likeService.getIds(getRequiredUserId()));
    }
}