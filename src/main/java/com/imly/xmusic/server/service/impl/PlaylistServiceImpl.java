package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.mapper.PlaylistMapper;
import com.imly.xmusic.server.service.PlaylistService;
import com.imly.xmusic.server.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {
    private final UserService userService;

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
