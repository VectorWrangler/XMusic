package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/playlist")
@Tag(name = "歌单接口", description = "歌单相关接口")
public class PlaylistController {

}
