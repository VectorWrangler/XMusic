package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.dto.playlist.CreatePlaylistDTO;
import com.imly.xmusic.server.service.PlaylistService;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/playlist")
@Tag(name = "歌单接口", description = "歌单相关接口")
public class PlaylistController extends BaseController {

    private final PlaylistService playlistService;

    @PostMapping("/add")
    @Operation(summary = "创建歌单")
    public Result<PlaylistDetailVO> createPlaylist(@RequestBody CreatePlaylistDTO createPlaylistDTO) {
        var playListId = playlistService.createPlaylist(
                createPlaylistDTO,
                PlaylistType.NORMAL,
                getRequiredUserId()
        ).getId();

        return Result.success(
                playlistService.getPlaylistDetail(playListId, getRequiredUserId())
        );
    }

    @GetMapping
    @Operation(summary = "查看歌单详情")
    public Result<PlaylistDetailVO> playlistDetail(@RequestParam Long id) {
        return Result.success(
                playlistService.getPlaylistDetail(id, getRequiredUserId())
        );
    }

}
