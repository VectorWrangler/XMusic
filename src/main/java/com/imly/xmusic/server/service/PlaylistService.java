package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.dto.playlist.CreatePlaylistDTO;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;


public interface PlaylistService extends IService<Playlist> {

    /**
     * 创建歌单
     */
    Playlist createPlaylist(CreatePlaylistDTO createPlaylistDTO, PlaylistType type, Long userId);

    /**
     * 获取或创建默认歌单（喜欢/最近播放）
     */
    Playlist getOrCreateDefaultPlaylist(PlaylistType type, Long userId);

    /**
     * 根据类型获取用户歌单
     */
    Playlist getUserPlaylistByType(PlaylistType type, Long userId);

    /**
     * 获取歌单详情（需要传入当前用户ID，用于权限校验）
     */
    PlaylistDetailVO getPlaylistDetail(Long playlistId, Long currentUserId);
}
