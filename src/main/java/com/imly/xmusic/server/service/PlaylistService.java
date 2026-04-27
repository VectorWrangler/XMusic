package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.entity.Playlist;

public interface PlaylistService extends IService<Playlist> {

    /**
     * 创建歌单（当前用户）
     */
    Playlist createPlaylist(String name, PlaylistType type);

    /**
     * 获取或创建默认歌单（当前用户的 FAVORITE/RECENT）
     */
    Playlist getOrCreateDefaultPlaylist(PlaylistType type);

    /**
     * 获取当前用户指定类型的歌单
     */
    Playlist getUserPlaylistByType(PlaylistType type);

}
