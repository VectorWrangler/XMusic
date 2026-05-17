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
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {
    private final UserService userService;
    private final PlaylistSongMapper playlistSongMapper;
    private final SongMapper songMapper;
    private final SongService songService;
    private final PlaylistService playlistService;

    @Override
    @Transactional
    public void like(Long songId) {
        validateSongExists(songId);
        Long userId = getCurrentUserId();
        Playlist favoritePlaylist = getOrCreateFavoritePlaylist();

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
        // 这里sort_order由触发器自动设置

        playlistSongMapper.insert(playlistSong);
        log.info("用户喜欢歌曲: userId={}, songId={}", userId, songId);

    }

    @Override
    @Transactional
    public void unlike(Long songId) {
        validateSongExists(songId);
        Long userId = getCurrentUserId();
        Playlist favoritePlaylist = getOrCreateFavoritePlaylist();

        // 从喜欢歌单移除
        playlistSongMapper.delete(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, favoritePlaylist.getId())
                        .eq(PlaylistSong::getSongId, songId)
        );

        log.info("用户取消喜欢歌曲：userId={}, songId={}", userId, songId);
    }

    @Override
    public boolean isLiked(Long songId) {
        Playlist favoritePlaylist = getOrCreateFavoritePlaylist();

        Long count = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, favoritePlaylist.getId())
                        .eq(PlaylistSong::getSongId, songId)
        );

        return count > 0;
    }

    @Override
    public PlaylistDetailVO getDetail() {
        Playlist playlist = getOrCreateFavoritePlaylist();

        // “喜欢”歌单使用第一首歌的封面作为歌单封面
        // String coverUrl = getFirstSongCoverUrl(playlist.getId());

        return playlistService.buildPlaylistDetail(playlist, getCurrentUserId());
    }

    @Override
    public PageResult<SongVO> getLikedSong(@NonNull PageDTO pageDTO) {
        Playlist favoritePlaylist = getOrCreateFavoritePlaylist();

        Page<PlaylistSong> playlistSongPage = playlistSongMapper.selectPage(
                new Page<>(pageDTO.getCurrent(), pageDTO.getSize()),
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, favoritePlaylist.getId())
                        .orderByAsc(PlaylistSong::getSortOrder)
        );

        if (playlistSongPage.getRecords().isEmpty()) {
            return new PageResult<>(playlistSongPage)
                    .map(ps -> null);
        }

        List<Long> songIds = playlistSongPage.getRecords().stream()
                .map(PlaylistSong::getSongId)
                .collect(Collectors.toList());

        // 批量查询歌曲并转换为 VO
        List<Song> songs = songMapper.selectByIds(songIds);
        Map<Long, Song> songMap = songs.stream()
                .collect(Collectors.toMap(Song::getId, Function.identity()));

        List<SongVO> songVOs = songService.convertAndFill(
                songIds.stream()
                        .map(songMap::get)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList())
        );

        Map<Long, SongVO> songVOMap = songVOs.stream()
                .collect(Collectors.toMap(SongVO::getId, Function.identity()));

        return new PageResult<>(playlistSongPage)
                .map(ps -> songVOMap.get(ps.getSongId()));
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        return userService.getCurrentUserId();
    }

    /**
     * 获取或创建当前用户的喜欢歌单
     */
    private Playlist getOrCreateFavoritePlaylist() {
        return playlistService.getOrCreateDefaultPlaylist(PlaylistType.FAVORITE);
    }

    private void validateSongExists(Long songId) {
        Song song = songMapper.selectById(songId);
        if (song == null) {
            log.error("歌曲不存在：songId={}", songId);
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND, "歌曲不存在");
        }
    }

    /**
     * 获取歌单中第一首歌曲的封面URL
     *
     * @param playlistId 歌单ID
     * @return 第一首歌曲的封面URL，如果没有歌曲则返回歌单默认封面
     */
//    private String getFirstSongCoverUrl(Long playlistId){
//        PlaylistSong firstSong = playlistSongMapper.selectOne(
//                new LambdaQueryWrapper<PlaylistSong>()
//                        .eq(PlaylistSong::getPlaylistId, playlistId)
//                        .orderByAsc(PlaylistSong::getSortOrder)
//                        .last("LIMIT 1")
//        );
//
//        if (firstSong == null) {
//            return null;
//        }
//    }
}
