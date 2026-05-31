package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.common.annotation.RateLimit;
import com.imly.xmusic.server.common.constants.RedisKeys;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.dto.BatchRemoveDTO;
import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.dto.RecordPlayDTO;
import com.imly.xmusic.server.dto.SyncProgressDTO;
import com.imly.xmusic.server.service.RecentPlayService;
import com.imly.xmusic.server.vo.ProgressItemVO;
import com.imly.xmusic.server.vo.RecentPlayItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 最近播放接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/recent-play")
@Tag(name = "最近播放接口", description = "最近播放记录相关接口")
@Validated
public class RecentPlayController extends BaseController {

    private final RecentPlayService recentPlayService;

    @PostMapping("/record")
    @RateLimit(key = RedisKeys.RECENT_RATE_RECORD, maxRequests = 3, windowSeconds = 1)
    @Operation(summary = "上报播放记录", description = "上报一条播放记录，自动同步到最近播放列表")
    public Result<Map<String, String>> recordPlay(@Valid @RequestBody RecordPlayDTO dto) {
        String historyId = recentPlayService.recordPlay(getRequiredUserId(), dto);
        return Result.success(Map.of("historyId", historyId));
    }

    @GetMapping("/list")
    @RateLimit(key = RedisKeys.RECENT_RATE_LIST, maxRequests = 60, windowSeconds = 60)
    @Operation(summary = "获取最近播放列表", description = "分页获取当前用户的最近播放记录")
    public Result<PageResult<RecentPlayItemVO>> getRecentPlayList(@Valid PageDTO pageDTO) {
        return Result.success(recentPlayService.getRecentPlayList(getRequiredUserId(), pageDTO));
    }

    @DeleteMapping("/song/{songId}")
    @Operation(summary = "移除单条记录", description = "从最近播放中移除指定歌曲")
    public Result<Void> removeSong(
            @Parameter(description = "歌曲ID") @PathVariable Long songId) {
        recentPlayService.removeSong(getRequiredUserId(), songId);
        return Result.success();
    }

    @PostMapping("/batch-remove")
    @Operation(summary = "批量移除记录", description = "批量从最近播放中移除指定歌曲")
    public Result<Map<String, Integer>> batchRemove(@Valid @RequestBody BatchRemoveDTO dto) {
        return Result.success(recentPlayService.batchRemove(getRequiredUserId(), dto));
    }

    @DeleteMapping("/clear")
    @RateLimit(key = RedisKeys.RECENT_RATE_CLEAR, maxRequests = 5, windowSeconds = 3600)
    @Operation(summary = "清空最近播放", description = "清空当前用户的所有最近播放记录")
    public Result<Map<String, Integer>> clearAll() {
        return Result.success(recentPlayService.clearAll(getRequiredUserId()));
    }

    @PostMapping("/progress")
    @Operation(summary = "同步播放进度", description = "同步指定歌曲的播放进度")
    public Result<Void> syncProgress(@Valid @RequestBody SyncProgressDTO dto) {
        recentPlayService.syncProgress(getRequiredUserId(), dto);
        return Result.success();
    }

    @GetMapping("/progress")
    @Operation(summary = "获取播放进度", description = "获取最近有播放进度的歌曲列表")
    public Result<List<ProgressItemVO>> getProgress(
            @Parameter(description = "返回数量，最大50", example = "10")
            @RequestParam(defaultValue = "10") int limit) {

        if (limit < 1) limit = 1;
        if (limit > 50) limit = 50;

        return Result.success(recentPlayService.getProgress(getRequiredUserId(), limit));
    }
}
