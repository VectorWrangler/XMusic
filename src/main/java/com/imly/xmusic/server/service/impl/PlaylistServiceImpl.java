package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.entity.PlaylistSong;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.PlaylistMapper;
import com.imly.xmusic.server.mapper.PlaylistSongMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.PlaylistService;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.utils.S3Util;
import com.imly.xmusic.server.vo.auth.UserInfoVO;
import com.imly.xmusic.server.vo.cover.PlaylistDetailVO;
import com.imly.xmusic.server.vo.cover.PreviewTracksVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {
    private final UserService userService;
    private final PlaylistSongMapper playlistSongMapper;
    private final SongMapper songMapper;
    private final S3Util s3Util;

    @Override
    @Transactional
    public Playlist createPlaylist(String name, PlaylistType type) {
        Long userId = getCurrentUserId();

        Playlist playlist = new Playlist();
        playlist.setUserId(userId);
        playlist.setName(name);
        playlist.setType(type);

        save(playlist);
        log.info("创建歌单成功: userId={}, name={}, type={}", userId, name, type);
        return playlist;
    }

    @Override
    @Transactional
    public Playlist getOrCreateDefaultPlaylist(PlaylistType type) {
        Long userId = getCurrentUserId();

        // 只支持 FAVORITE 和 RECENT 类型
        if (type != PlaylistType.FAVORITE && type != PlaylistType.RECENT) {
            throw new IllegalArgumentException("只支持 FAVORITE 和 RECENT 类型");
        }

        // 查询是否存在
        Playlist playlist = getUserPlaylistByType(type);

        // 不存在则创建
        if (playlist == null) {
            String name = type == PlaylistType.FAVORITE ? "{FAVORITE}" : "{RECENT}";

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
    public Playlist getUserPlaylistByType(PlaylistType type) {
        Long userId = getCurrentUserId();

        return getOne(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .eq(Playlist::getType, type)
        );
    }

    @Override
    public PlaylistDetailVO getPlaylistDetail(Long playlistId) {
        Long currentUserId = getCurrentUserId();
        return getPlaylistDetail(playlistId, currentUserId);
    }

    @Override
    public PlaylistDetailVO getPlaylistDetail(Long playlistId, Long currentUserId) {
        // 1. 查询歌单基本信息
        Playlist playlist = getById(playlistId);
        if (playlist == null) {
            throw new BusinessException(ErrorCode.PLAYLIST_NOT_FOUND);
        }

        // 2. 权限校验（隐私歌单只能创建者查看）
        if (playlist.getPrivacy() != PlaylistPrivacy.PUBLIC && !playlist.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.PERMISSION_ERROR, "无权查看此歌单");
        }

        // 3. 复用构建方法
        return buildPlaylistDetail(playlist, currentUserId);
    }

    @Override
    public PlaylistDetailVO buildPlaylistDetail(Playlist playlist, Long currentUserId) {
        // 1. 查询创建者信息
        UserInfoVO creator = userService.getUserInfo(playlist.getUserId());

        // 2. 查询前2首预览歌曲
        PreviewTracksVO previewSongs = getPreviewSongs(playlist.getId());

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
     * 获取预览歌曲（前2首歌名）
     */
    private PreviewTracksVO getPreviewSongs(Long playlistId) {
        List<String> songNames = playlistSongMapper.selectList(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByAsc(PlaylistSong::getSortOrder)
                        .last("LIMIT 2")
        ).stream()
                .map(PlaylistSong::getSongId)
                .toList()
                .stream()
                .map(songId -> {
                    Song song = songMapper.selectOne(
                            new LambdaQueryWrapper<Song>()
                                    .select(Song::getName)
                                    .eq(Song::getId, songId)
                    );
                    return song != null ? song.getName() : null;
                })
                .toList();

        String first = !songNames.isEmpty() ? songNames.get(0) : null;
        String second = songNames.size() > 1 ? songNames.get(1) : null;

        return new PreviewTracksVO(first, second);
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        return userService.getCurrentUserId();
    }

    /**
     * 获取当前用户昵称
     */
    private String getCurrentUserNickname() {
        return userService.getCurrentUserInfo().nickname();
    }
}
