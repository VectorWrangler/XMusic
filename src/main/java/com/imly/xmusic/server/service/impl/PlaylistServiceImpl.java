package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy;
import com.imly.xmusic.server.dto.playlist.CreatePlaylistDTO;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.entity.PlaylistSong;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.PlaylistMapper;
import com.imly.xmusic.server.mapper.PlaylistSongMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.PlaylistService;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.vo.SimpleUserInfoVO;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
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

    @Lazy
    @Autowired
    private PlaylistService self;



    @Override
    @Transactional
    public Playlist createPlaylist(CreatePlaylistDTO dto, PlaylistType type, Long userId) {
        Playlist playlist = new Playlist();
        playlist.setUserId(userId);
        playlist.setName(dto.name());
        playlist.setDescription(dto.description());
        playlist.setPrivacy(dto.privacy());
        playlist.setType(type);

        save(playlist);
        log.info("创建歌单成功: userId={}, name={}, type={}", userId, dto.name(), type);
        return playlist;
    }

    /**
     * 根据ID获取歌单（带缓存）
     */
    @Override
    @Cacheable(value = "playlist", key = "#id", unless = "#result == null")
    public Playlist getById(Long id) {
        log.info(">>> 缓存未命中，从数据库查询歌单: id={}", id);
        return super.getById(id);
    }

    @Override
    @Transactional
    public Playlist getOrCreateDefaultPlaylist(PlaylistType type, Long userId) {
        // 只支持 FAVORITE 和 RECENT 类型
        if (type != PlaylistType.FAVORITE && type != PlaylistType.RECENT) {
            throw new IllegalArgumentException("只支持 FAVORITE 和 RECENT 类型");
        }

        // 查询是否存在
        Playlist playlist = getUserPlaylistByType(type, userId);

        // 不存在则创建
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
    public Playlist getUserPlaylistByType(PlaylistType type, Long userId) {
        return getOne(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .eq(Playlist::getType, type)
        );
    }

    @Override
    @Cacheable(value = "playlistDetail", key = "#playlistId", unless = "#result == null")
    public PlaylistDetailVO getPlaylistDetail(Long playlistId, Long currentUserId) {
        // 1. 查询歌单基本信息
        Playlist playlist = self.getById(playlistId);
        if (playlist == null) {
            throw new BusinessException(ErrorCode.PLAYLIST_NOT_FOUND);
        }

        // 2. 权限校验（隐私歌单只能创建者查看）
        if (playlist.getPrivacy() != PlaylistPrivacy.PUBLIC && !playlist.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.PERMISSION_ERROR, "无权查看此歌单");
        }

        // 3. 复用构建方法
        return buildPlaylistDetail(playlist);
    }

    private PlaylistDetailVO buildPlaylistDetail(Playlist playlist) {
        // 1. 查询创建者信息
        SimpleUserInfoVO creator = userService.getSimpleUserInfo(playlist.getUserId());

        // 2. 查询前3首预览歌曲
        List<SongVO> previewSongs = self.getPreviewSongs(playlist.getId());

        // 3. 构建VO
        return new PlaylistDetailVO(
                playlist.getId(),
                playlist.getName(),
                s3Util.generatePresignedUrl(playlist.getCoverUrl()),
                null,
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

    /**
     * 获取预览歌曲（前3首歌曲的详细信息）
     */
    @Override
    @Cacheable(value = "playlistPreviewSongs", key = "#playlistId", unless = "#result == null || #result.isEmpty()")
    public List<SongVO> getPreviewSongs(Long playlistId) {
        // 查询歌单中的前3首歌曲关联
        List<PlaylistSong> playlistSongs = playlistSongMapper.selectList(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByAsc(PlaylistSong::getSortOrder)
                        .last("LIMIT 3")
        );

        if (playlistSongs.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取歌曲ID列表
        List<Long> songIds = playlistSongs.stream()
                .map(PlaylistSong::getSongId)
                .collect(Collectors.toList());

        // 批量查询歌曲详情
        List<Song> songs = songMapper.selectByIds(songIds);

        // 保持歌单中的顺序
        Map<Long, Song> songMap = songs.stream()
                .collect(Collectors.toMap(Song::getId, Function.identity()));

        List<Song> orderedSongs = playlistSongs.stream()
                .map(ps -> songMap.get(ps.getSongId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 转换为 SongVO（包含艺人、专辑等完整信息）
        return songService.convertAndFill(orderedSongs);
    }
}