package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;


public interface PlaylistService extends IService<Playlist> {

    /**
     * 创建歌单
     */
    Playlist createPlaylist(String name, PlaylistType type);

    /**
     * 获取或创建默认歌单（喜欢/最近播放）
     */
    Playlist getOrCreateDefaultPlaylist(PlaylistType type);

    /**
     * 根据类型获取用户歌单
     */
    Playlist getUserPlaylistByType(PlaylistType type);

    /**
     * 获取歌单详情（使用当前登录用户）
     */
    PlaylistDetailVO getPlaylistDetail(Long playlistId);

    /**
     * 获取歌单详情（指定用户ID，用于权限校验）
     */
    PlaylistDetailVO getPlaylistDetail(Long playlistId, Long currentUserId);

    /**
     * 根据已查询的 Playlist 实体构建详情 VO（避免重复查询数据库）
     *
     * @param playlist      已查询的歌单实体
     * @param currentUserId 当前用户ID
     * @return 歌单详情VO
     */
    PlaylistDetailVO buildPlaylistDetail(Playlist playlist, Long currentUserId);
}
