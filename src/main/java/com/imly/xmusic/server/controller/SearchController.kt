package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.PageResult
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.SongSearchDTO
import com.imly.xmusic.server.service.SearchService
import com.imly.xmusic.server.vo.SongVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/search")
@Tag(name = "搜索接口", description = "搜索相关接口")
class SearchController(
    private val searchService: SearchService
) {

    @GetMapping("/songs")
    @Operation(summary = "搜索歌曲")
    fun searchSongs(@Valid @ModelAttribute searchDTO: SongSearchDTO): Result<PageResult<SongVO>> {
        val result = searchService.searchByKeyword(searchDTO)
        return Result.success("操作成功", result)
    }
}
