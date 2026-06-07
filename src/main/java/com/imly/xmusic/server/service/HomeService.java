package com.imly.xmusic.server.service;

import com.imly.xmusic.server.vo.HomeRecommendVO;
import com.imly.xmusic.server.vo.SongVO;

import java.util.List;

/**
 * 首页推荐服务接口
 */
public interface HomeService {

    /**
     * 获取首页聚合推荐数据
     *
     * @param userId 当前用户ID（可为null，未登录时仅返回公共推荐）
     * @return 聚合推荐VO
     */
    HomeRecommendVO getHomeRecommend(Long userId);

    /**
     * 获取每日歌曲推荐（高播放量歌曲随机选取）
     *
     * @param limit 返回数量
     * @return 歌曲VO列表
     */
    List<SongVO> getDailySongs(int limit);
}
