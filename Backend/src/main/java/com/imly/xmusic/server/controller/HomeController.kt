package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.service.HomeService
import com.imly.xmusic.server.vo.HomeRecommendVO
import com.imly.xmusic.server.vo.SongVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@Tag(name = "首页接口", description = "首页推荐相关接口")
class HomeController(
    private val homeService: HomeService
) : BaseController() {

    @GetMapping("/home/recommend")
    @Operation(summary = "首页聚合推荐", description = "获取首页推荐数据（歌单、歌手、新碟）。登录后返回个性化歌单推荐")
    fun getHomeRecommend(): Result<HomeRecommendVO> {
        return Result.success(homeService.getHomeRecommend(getCurrentUserId()))
    }

    @GetMapping("/songs/daily")
    @Operation(summary = "每日歌曲推荐", description = "每日随机推荐 30 首歌曲，Redis 缓存 24 小时")
    fun getDailySongs(): Result<List<SongVO>> {
        return Result.success(homeService.getDailySongs())
    }
}
