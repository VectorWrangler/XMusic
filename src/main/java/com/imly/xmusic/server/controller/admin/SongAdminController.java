package com.imly.xmusic.server.controller.admin;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/songs")
@RequiredArgsConstructor
@Tag(name = "歌曲管理")
public class SongAdminController {


}
