package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.entity.PlaylistSong;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.PlaylistSongMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.LikeService;
import com.imly.xmusic.server.service.PlaylistService;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {
    private final PlaylistSongMapper playlistSongMapper;
    private final SongMapper songMapper;
    private final SongService songService;
    private final PlaylistService playlistService;

    @Override
    @Transactional
    public void like(Long userId, Long songId) {
        validateSongExists(songId);
        Playlist favoritePlaylist = getOrCreateFavoritePlaylist(userId);

        // 检查是否存在
        Long count = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, favoritePlaylist.getId())
                        .eq(PlaylistSong::getSongId, songId)
        );

        if (count > 0) {
            log.warn("歌曲已被添加到喜欢：userId={}, songId={}", userId, songId);
            return;
        }

        // 添加到喜欢歌单
        PlaylistSong playlistSong = new PlaylistSong();
        playlistSong.setSongId(songId);
        playlistSong.setPlaylistId(favoritePlaylist.getId());

        playlistSongMapper.insert(playlistSong);

        playlistService.evictAllPlaylistSongsCache(favoritePlaylist.getId());
        playlistService.evictPlaylistPreviewSongsCache(favoritePlaylist.getId());
        log.info("用户喜欢歌曲: userId={}, songId={}", userId, songId);
    }

    @Override
    @Transactional
    public void unlike(Long userId, Long songId) {
        validateSongExists(songId);
        Playlist favoritePlaylist = getOrCreateFavoritePlaylist(userId);

        // 从喜欢歌单移除
        playlistSongMapper.delete(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, favoritePlaylist.getId())
                        .eq(PlaylistSong::getSongId, songId)
        );


        playlistService.evictAllPlaylistSongsCache(favoritePlaylist.getId());
        playlistService.evictPlaylistPreviewSongsCache(favoritePlaylist.getId());
        log.info("用户取消喜欢歌曲：userId={}, songId={}", userId, songId);
    }

    @Override
    public boolean isLiked(Long userId, Long songId) {
        Playlist favoritePlaylist = getOrCreateFavoritePlaylist(userId);

        Long count = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, favoritePlaylist.getId())
                        .eq(PlaylistSong::getSongId, songId)
        );

        return count > 0;
    }

    @Override
    public PlaylistDetailVO getDetail(Long userId) {
        Playlist playlist = playlistService.getUserPlaylistByType(PlaylistType.FAVORITE, userId);

        return playlistService.getPlaylistDetail(playlist.getId(), userId);
    }

    @Override
    public PageResult<SongVO> getLikedSong(Long userId, @NonNull PageDTO pageDTO) {
        Playlist favoritePlaylist = playlistService.getUserPlaylistByType(PlaylistType.FAVORITE, userId);
        if (favoritePlaylist == null) {
            return PageResult.empty();
        }

        // 委托给 PlaylistService
        return playlistService.getPlaylistSongs(favoritePlaylist.getId(), pageDTO);
    }

    /**
     * 获取或创建当前用户的喜欢歌单
     */
    private Playlist getOrCreateFavoritePlaylist(Long userId) {
        return playlistService.getOrCreateDefaultPlaylist(PlaylistType.FAVORITE, userId);
    }

    private void validateSongExists(Long songId) {
        Song song = songMapper.selectById(songId);
        if (song == null) {
            log.error("歌曲不存在：songId={}", songId);
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND, "歌曲不存在");
        }
    }
}