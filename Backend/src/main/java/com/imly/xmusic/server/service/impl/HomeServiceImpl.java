package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.*;
import com.imly.xmusic.server.vo.*;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * 首页推荐服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private static final int DAILY_LIMIT = 30;

    private final PlaylistService playlistService;
    private final ArtistService artistService;
    private final AlbumService albumService;
    private final SongService songService;
    private final SongMapper songMapper;
    private final SongTagService songTagService;

    @Override
    public HomeRecommendVO getHomeRecommend(Long userId) {
        // 歌单推荐（登录用户返回个人歌单，未登录返回空）
        List<PlaylistDetailVO> playlists = Collections.emptyList();
        String playlistName = "推荐歌单";
        if (userId != null) {
            try {
                playlists = playlistService.getUserPlaylistDetails(userId);
                playlistName = "专属歌单";
            } catch (Exception e) {
                log.warn("获取用户歌单失败: userId={}", userId, e);
            }
        }

        // 热门艺人（top 6）
        List<ArtistVO> topArtists = artistService.getTopArtists(6);

        // 新碟上架（最新 6 张）
        List<AlbumVO> newAlbums = albumService.getNewAlbums(6);

        // 系统歌单（精选/流行/民谣/电音/国风）
        List<PlaylistDetailVO> systemPlaylists = songTagService.getSystemPlaylists();
        if (systemPlaylists.isEmpty() && !songTagService.isReady()) {
            log.info("系统歌单尚未生成，异步触发生成...");
            songTagService.refreshAll();
        }

        HomeRecommendVO vo = new HomeRecommendVO();
        vo.setPlaylist(new HomePlaylistSection(playlistName, playlists));
        vo.setArtist(new HomeArtistSection("歌手推荐", topArtists));
        vo.setAlbum(new HomeAlbumSection("新碟上架", newAlbums));
        vo.setSystemPlaylist(new HomePlaylistSection("系统推荐", systemPlaylists));
        return vo;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "dailySongs", key = "T(java.time.LocalDate).now().toString()",
            unless = "#result == null || #result.isEmpty()")
    public List<SongVO> getDailySongs() {
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.last("ORDER BY RANDOM() LIMIT " + DAILY_LIMIT);

        List<Song> songs = songMapper.selectList(wrapper);
        if (songs.isEmpty()) {
            return Collections.emptyList();
        }

        return songService.convertAndFill(songs);
    }
}
