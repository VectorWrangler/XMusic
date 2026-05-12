package com.imly.xmusic.server.controller.admin;

import com.imly.xmusic.server.common.result.R;
import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.dto.admin.SongQueryDTO;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.admin.SongAdminVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/songs")
@RequiredArgsConstructor
@Tag(name = "歌曲管理")
public class SongAdminController {

    private final SongService songService;

    @PostMapping
    @Operation(summary = "创建歌曲")
    public R<SongAdminVO> createSong(@Valid @RequestBody SongCreateDTO dto) {
        return R.success(songService.createSong(dto));
    }

    @GetMapping
    @Operation(summary = "查询")
    public R<PageResult<SongAdminVO>> pageQuery(@Valid SongQueryDTO dto)  {
        return R.success(songService.pageQuery(dto));
    }

}
