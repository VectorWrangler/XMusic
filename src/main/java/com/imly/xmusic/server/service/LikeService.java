package com.imly.xmusic.server.service;

import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.NonNull;

import java.util.List;

public interface LikeService {
    /**
     * 喜欢歌曲
     */
    void like(Long userId, Long songId);

    /**
     * 取消喜欢
     */
    void unlike(Long userId, Long songId);

    /**
     * 检查是否已喜欢
     */
    boolean isLiked(Long userId, Long songId);

    /**
     * 获取喜欢歌单详情
     */
    PlaylistDetailVO getDetail(Long userId);

    /**
     * 获取歌单ID列表
     */
    List<Long> getIds(Long userId);

    /**
     * 获取喜欢的歌曲列表
     */
    PageResult<SongVO> getLikedSong(Long userId, @NonNull PageDTO pageDTO);
}
