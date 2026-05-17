package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.dto.SongSearchDTO;
import com.imly.xmusic.server.service.SearchService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/search")
@Tag(name = "搜索接口", description = "搜索相关接口")
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/songs")
    @Operation(summary = "搜索歌曲")
    public Result<PageResult<SongVO>> searchSongs(@Valid @RequestBody SongSearchDTO searchDTO){
        PageResult<SongVO> result = searchService.searchByKeyword(searchDTO);
        return Result.success("搜索成功", result);
    }
}
