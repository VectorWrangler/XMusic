package com.imly.xmusic.server.service;

import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;

public interface LikeService {
    /**
     * 喜欢歌曲
     */
    void like(Long songId);

    /**
     * 取消喜欢
     */
    void unlike(Long songId);

    /**
     * 查询是否喜欢
     */
    boolean isLiked(Long songId);

    PlaylistDetailVO getDetail();

    /**
     * 获取用户喜欢的歌曲列表（分页）
     */
    PageResult<SongVO> getLikedSong(PageDTO pageDTO);
}
