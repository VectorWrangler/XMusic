package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.enums.Watermark;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.dto.playlist.CreatePlaylistDTO;
import com.imly.xmusic.server.entity.Album;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.entity.PlaylistSong;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.AlbumMapper;
import com.imly.xmusic.server.mapper.PlaylistMapper;
import com.imly.xmusic.server.mapper.PlaylistSongMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.ImageService;
import com.imly.xmusic.server.service.PlaylistService;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.vo.SimpleUserInfoVO;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {

    private final UserService userService;
    private final PlaylistSongMapper playlistSongMapper;
    private final SongMapper songMapper;
    private final S3Util s3Util;
    private final SongService songService;
    private final ImageService imageService;
    private final AlbumMapper albumMapper;

    @Lazy
    @Autowired
    private PlaylistService self;

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "userPlaylist", key = "#userId + '_' + #type"),
            @CacheEvict(value = "playlist", key = "#result.id", condition = "#result != null")
    })
    public Playlist createPlaylist(CreatePlaylistDTO dto, PlaylistType type, Long userId) {
        Playlist playlist = new Playlist();
        playlist.setUserId(userId);
        playlist.setName(dto.getName());
        playlist.setDescription(dto.getDescription());
        playlist.setPrivacy(dto.getPrivacy());
        playlist.setType(type);

        save(playlist);
        log.info("创建歌单成功: userId={}, name={}, type={}", userId, dto.getName(), type);
        return playlist;
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "playlist", key = "#playlistId"),
            @CacheEvict(value = "playlistSongs", allEntries = true),
            @CacheEvict(value = "playlistPreviewSongs", key = "#playlistId"),
            @CacheEvict(value = "playlistDetail", key = "#playlistId"),
            @CacheEvict(value = "playlistSongIds", key = "#playlistId")
    })
    public void addSongsToPlaylist(Long playlistId, List<Long> songIds) {
        for (Long songId : songIds) {
            Long count = playlistSongMapper.selectCount(
                    new LambdaQueryWrapper<PlaylistSong>()
                            .eq(PlaylistSong::getPlaylistId, playlistId)
                            .eq(PlaylistSong::getSongId, songId)
            );

            if (count > 0) {
                log.warn("歌曲已存在于歌单: playlistId={}, songId={}", playlistId, songId);
                continue;
            }

            PlaylistSong playlistSong = new PlaylistSong();
            playlistSong.setPlaylistId(playlistId);
            playlistSong.setSongId(songId);
            playlistSongMapper.insert(playlistSong);

            log.info("添加歌曲到歌单成功: playlistId={}, songId={}", playlistId, songId);
        }
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "playlistSongs", allEntries = true),
            @CacheEvict(value = "playlistPreviewSongs", key = "#playlistId"),
            @CacheEvict(value = "playlistDetail", key = "#playlistId"),
            @CacheEvict(value = "playlist", key = "#playlistId")
    })
    public void removeSongsFromPlaylist(Long playlistId, List<Long> songIds) {
        for (Long songId : songIds) {
            int deleted = playlistSongMapper.delete(
                    new LambdaQueryWrapper<PlaylistSong>()
                            .eq(PlaylistSong::getPlaylistId, playlistId)
                            .eq(PlaylistSong::getSongId, songId)
            );

            if (deleted == 0) {
                log.warn("歌曲不存在于歌单: playlistId={}, songId={}", playlistId, songId);
            } else {
                log.info("从歌单移除歌曲成功: playlistId={}, songId={}", playlistId, songId);
            }
        }
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "playlist", key = "#playlistId"),
            @CacheEvict(value = "playlistDetail", key = "#playlistId")
    })
    public void updateCoverFromFirstSong(Long playlistId) {
        Playlist playlist = self.getById(playlistId);
        if (playlist == null) {
            log.warn("歌单不存在: playlistId={}", playlistId);
            return;
        }

        PlaylistSong firstSong = playlistSongMapper.selectOne(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByDesc(PlaylistSong::getSortOrder)
                        .last("LIMIT 1")
        );

        if (firstSong == null) {
            log.info("歌单暂无歌曲，不更新封面: playlistId={}", playlistId);
            return;
        }

        String originalCoverKey = getSongCoverKey(firstSong.getSongId());
        if (StringUtils.isBlank(originalCoverKey)) {
            log.info("歌曲无封面，不更新歌单封面: playlistId={}", playlistId);
            return;
        }

        // 歌单封面统一放到 covers/playlist/{id}.webp
        String playlistCoverKey = String.format("covers/playlist/%d.webp", playlistId);

        // 更新数据库中的 coverUrl
        playlist.setCoverUrl(playlistCoverKey);
        updateById(playlist);

        // 根据歌单类型决定是否添加水印
        if (playlist.getType() == PlaylistType.FAVORITE) {
            // 收藏歌单：生成带水印的封面
            imageService.generateWatermarkedImage(originalCoverKey, playlistCoverKey, Watermark.HEART);
        } else {
            // 普通歌单：直接复制原图
            imageService.copyImage(originalCoverKey, playlistCoverKey);
        }

        log.info("更新歌单封面成功: playlistId={}, coverUrl={}, type={}", playlistId, playlistCoverKey, playlist.getType());
    }

    private String getSongCoverKey(Long songId) {
        if (songId == null) {
            return null;
        }

        Song song = songMapper.selectById(songId);
        if (song == null || song.getAlbumId() == null) {
            return null;
        }

        Album album = albumMapper.selectById(song.getAlbumId());
        return album != null ? album.getCoverUrl() : null;
    }

    @Override
    @Cacheable(value = "playlist", key = "#id", unless = "#result == null")
    public Playlist getById(Long id) {
        log.info(">>> 缓存未命中，从数据库查询歌单: id={}", id);
        return super.getById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = "userPlaylist", key = "#userId + '_' + #type")
    public Playlist getOrCreateDefaultPlaylist(PlaylistType type, Long userId) {
        if (type != PlaylistType.FAVORITE && type != PlaylistType.RECENT) {
            throw new IllegalArgumentException("只支持 FAVORITE 和 RECENT 类型");
        }

        Playlist playlist = self.getUserPlaylistByType(type, userId);

        if (playlist == null) {
            String name = type == PlaylistType.FAVORITE ? "我喜欢" : "最近播放";

            playlist = new Playlist();
            playlist.setUserId(userId);
            playlist.setName(name);
            playlist.setType(type);

            save(playlist);
            log.info("创建用户默认歌单: userId={}, type={}, name={}", userId, type, name);
        }

        return playlist;
    }

    @Override
    @Cacheable(value = "userPlaylist", key = "#userId + '_' + #type", unless = "#result == null")
    public Playlist getUserPlaylistByType(PlaylistType type, Long userId) {
        log.info(">>> 缓存未命中，从数据库查询用户歌单: userId={}, type={}", userId, type);

        return getOne(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .eq(Playlist::getType, type)
        );
    }

    @Override
    public List<Playlist> getUserPlaylists(Long userId) {
        return list(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .eq(Playlist::getType, PlaylistType.NORMAL)
                        .orderByDesc(Playlist::getCreateTime)
        );
    }

    @Override
    public List<PlaylistDetailVO> getUserPlaylistDetails(Long userId) {
        List<Playlist> playlists = getUserPlaylists(userId);
        return playlists.stream()
                .map(this::buildPlaylistDetail)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "playlistDetail", key = "#playlistId", unless = "#result == null")
    public PlaylistDetailVO getPlaylistDetail(Long playlistId, Long currentUserId) {
        log.info(">>> 缓存未命中，执行数据库查询: playlistId={}", playlistId);

        Playlist playlist = self.getById(playlistId);
        if (playlist == null) {
            throw new BusinessException(ErrorCode.PLAYLIST_NOT_FOUND);
        }

        if (playlist.getPrivacy() != PlaylistPrivacy.PUBLIC && !playlist.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.PERMISSION_ERROR, "无权查看此歌单");
        }

        return buildPlaylistDetail(playlist);
    }

    private PlaylistDetailVO buildPlaylistDetail(Playlist playlist) {
        SimpleUserInfoVO creator = userService.getSimpleUserInfo(playlist.getUserId());
        List<SongVO> previewSongs = self.getPreviewSongs(playlist.getId());

        String coverUrl = s3Util.generatePresignedUrl(playlist.getCoverUrl());
        com.imly.xmusic.server.vo.ImageSizeVO imageSizes = imageService.getImageSizes(playlist.getCoverUrl());

        return new PlaylistDetailVO(
                playlist.getId(),
                playlist.getName(),
                coverUrl,
                imageSizes,
                playlist.getDescription(),
                creator,
                playlist.getSongCount(),
                null,
                playlist.getUserId(),
                playlist.getPrivacy(),
                playlist.getPlayCount(),
                false,
                0L,
                0L,
                0L,
                playlist.getCreateTime().atZone(ZoneOffset.systemDefault()).toInstant().toEpochMilli(),
                playlist.getUpdateTime().atZone(ZoneOffset.systemDefault()).toInstant().toEpochMilli(),
                previewSongs
        );
    }

    @Override
    @Cacheable(value = "playlistSongs", key = "#playlistId + '_' + #pageDTO.current + '_' + #pageDTO.size",
            unless = "#result == null || #result.records.isEmpty()")
    public PageResult<SongVO> getPlaylistSongs(Long playlistId, @NonNull PageDTO pageDTO) {
        log.info(">>> 缓存未命中，从数据库查询歌单歌曲: playlistId={}, page={}, size={}",
                playlistId, pageDTO.getCurrent(), pageDTO.getSize());

        Page<PlaylistSong> playlistSongPage = playlistSongMapper.selectPage(
                new Page<>(pageDTO.getCurrent(), pageDTO.getSize()),
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByDesc(PlaylistSong::getSortOrder)
        );

        if (playlistSongPage.getRecords().isEmpty()) {
            return new PageResult<>(playlistSongPage).map(ps -> null);
        }

        List<Long> songIds = playlistSongPage.getRecords().stream()
                .map(PlaylistSong::getSongId)
                .collect(Collectors.toList());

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

    @Override
    @Cacheable(value = "playlistPreviewSongs", key = "#playlistId", unless = "#result == null || #result.isEmpty()")
    public List<SongVO> getPreviewSongs(Long playlistId) {
        List<PlaylistSong> playlistSongs = playlistSongMapper.selectList(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByDesc(PlaylistSong::getSortOrder)
                        .last("LIMIT 3")
        );

        if (playlistSongs.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> songIds = playlistSongs.stream()
                .map(PlaylistSong::getSongId)
                .collect(Collectors.toList());

        List<Song> songs = songMapper.selectByIds(songIds);

        Map<Long, Song> songMap = songs.stream()
                .collect(Collectors.toMap(Song::getId, Function.identity()));

        List<Song> orderedSongs = playlistSongs.stream()
                .map(ps -> songMap.get(ps.getSongId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return songService.convertAndFill(orderedSongs);
    }

    @Override
    @Cacheable(value = "playlistSongIds", key = "#playlistId", unless = "#result == null || #result.isEmpty()")
    public List<Long> getIds(Long playlistId) {
        log.info(">>> 缓存未命中，从数据库查询歌单歌曲ID列表: playlistId={}", playlistId);

        List<PlaylistSong> playlistSongs = playlistSongMapper.selectList(
                new LambdaQueryWrapper<PlaylistSong>()
                        .select(PlaylistSong::getSongId)
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByDesc(PlaylistSong::getSortOrder)
        );
        return playlistSongs.stream()
                .map(PlaylistSong::getSongId)
                .collect(Collectors.toList());
    }

    @Override
    @CacheEvict(value = "playlistSongs", key = "#playlistId + '_' + #current + '_' + #size")
    public void evictPlaylistSongsCache(Long playlistId, long current, long size) {
        log.info("清除歌单歌曲缓存: playlistId={}, page={}, size={}", playlistId, current, size);
    }

    @Override
    @CacheEvict(value = "playlistSongs", allEntries = true)
    public void evictAllPlaylistSongsCache(Long playlistId) {
        log.info("清除歌单所有歌曲缓存: playlistId={}", playlistId);
    }

    @Override
    @CacheEvict(value = "playlistPreviewSongs", key = "#playlistId")
    public void evictPlaylistPreviewSongsCache(Long playlistId) {
        log.info("清除歌单预览歌曲缓存: playlistId={}", playlistId);
    }

    @Override
    @CacheEvict(value = "playlistDetail", key = "#playlistId")
    public void evictPlaylistDetailCache(Long playlistId) {
        log.info("清除歌单详情缓存: playlistId={}", playlistId);
    }
}