package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.*;
import com.imly.xmusic.server.vo.*;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 首页推荐服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private final PlaylistService playlistService;
    private final ArtistService artistService;
    private final AlbumService albumService;
    private final SongService songService;
    private final SongMapper songMapper;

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

        HomeRecommendVO vo = new HomeRecommendVO();
        vo.setPlaylist(new HomePlaylistSection(playlistName, playlists));
        vo.setArtist(new HomeArtistSection("歌手推荐", topArtists));
        vo.setAlbum(new HomeAlbumSection("新碟上架", newAlbums));
        return vo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongVO> getDailySongs(int limit) {
        // 查询播放量最高的歌曲池（取 top 200 作为候选池，从中随机选取）
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Song::getPlayCount);
        wrapper.last("LIMIT 200");

        List<Song> songPool = songMapper.selectList(wrapper);
        if (songPool.isEmpty()) {
            return Collections.emptyList();
        }

        // 从候选池中随机选取 limit 首
        Random random = new Random();
        int actualLimit = Math.min(limit, songPool.size());
        Collections.shuffle(songPool, random);
        List<Song> selected = songPool.subList(0, actualLimit);

        return songService.convertAndFill(selected);
    }
}
