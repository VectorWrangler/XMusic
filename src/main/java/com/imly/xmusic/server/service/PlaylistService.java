package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.dto.playlist.CreatePlaylistDTO;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;

import java.util.List;


public interface PlaylistService extends IService<Playlist> {

    /**
     * 创建歌单
     */
    Playlist createPlaylist(CreatePlaylistDTO createPlaylistDTO, PlaylistType type, Long userId);

    /**
     * 添加歌曲到歌单（自动更新歌曲数量和封面）
     *
     * @param playlistId 歌单ID
     * @param songId     歌曲ID
     */
    void addSongToPlaylist(Long playlistId, Long songId);

    /**
     * 从歌单移除歌曲（自动更新歌曲数量和封面）
     *
     * @param playlistId 歌单ID
     * @param songId     歌曲ID
     */
    void removeSongFromPlaylist(Long playlistId, Long songId);

    /**
     * 更新歌单封面为第一首歌曲的封面
     * @param playlistId 歌单ID
     */
    void updateCoverFromFirstSong(Long playlistId);

    /**
     * 根据ID获取歌单（带缓存）
     */
    Playlist getById(Long id);


    /**
     * 获取或创建默认歌单（喜欢/最近播放）
     */
    Playlist getOrCreateDefaultPlaylist(PlaylistType type, Long userId);

    /**
     * 根据类型获取用户歌单
     */
    Playlist getUserPlaylistByType(PlaylistType type, Long userId);

    /**
     * 获取用户创建的普通歌单列表
     *
     * @param userId 用户ID
     * @return 歌单列表
     */
    List<Playlist> getUserPlaylists(Long userId);

    /**
     * 获取用户创建的普通歌单详情列表
     *
     * @param userId 用户ID
     * @return 歌单详情列表
     */
    List<PlaylistDetailVO> getUserPlaylistDetails(Long userId);

    /**
     * 获取歌单详情（需要传入当前用户ID，用于权限校验）
     */
    PlaylistDetailVO getPlaylistDetail(Long playlistId, Long currentUserId);

    /**
     * 分页查询歌单中的歌曲
     * @param playlistId 歌单ID
     * @param pageDTO 分页参数
     * @return 歌曲分页结果
     */
    PageResult<SongVO> getPlaylistSongs(Long playlistId, PageDTO pageDTO);

    /**
     * 获取预览歌曲（前3首歌曲的详细信息）
     */
    List<SongVO> getPreviewSongs(Long playlistId);

    /**
     * 获取歌单ID列表
     */
    List<Long> getIds(Long playlistId);

    /**
     * 清除歌单歌曲缓存（当歌单内容变化时调用）
     */
    void evictPlaylistSongsCache(Long playlistId, long current, long size);

    /**
     * 清除歌单所有分页缓存
     */
    void evictAllPlaylistSongsCache(Long playlistId);

    /**
     * 清除歌单预览歌曲缓存
     */
    void evictPlaylistPreviewSongsCache(Long playlistId);

    /**
     * 清除歌单详情缓存
     */
    void evictPlaylistDetailCache(Long playlistId);
}
