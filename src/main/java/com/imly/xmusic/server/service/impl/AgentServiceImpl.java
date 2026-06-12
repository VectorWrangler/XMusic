package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.dto.SongSearchDTO;
import com.imly.xmusic.server.service.*;
import com.imly.xmusic.server.vo.*;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Agent 工具服务实现：将现有 Service 包装为 @Tool 方法注册到 ChatClient。
 * @Tool description 面向 LLM（英文），返回值面向用户（中文）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final SearchService searchService;
    private final HomeService homeService;
    private final PlaylistService playlistService;
    private final SongService songService;

    @Override
    @Tool(description = """
            Search songs by keyword (matches against song name, artist name, album name).
            Returns a list of matching songs with ID, title, artist, and album info.""")
    public String searchSongs(
            @ToolParam(description = """
                    Search keyword, e.g. a song title, artist name, or album name""") String keyword,
            @ToolParam(description = "Max number of results to return. Default 10, max 20.") Integer size) {

        int pageSize = size == null ? 10 : Math.min(size, 20);
        SongSearchDTO dto = new SongSearchDTO();
        dto.setKeyword(keyword);
        dto.setSize(pageSize);
        dto.setCurrent(1);

        PageResult<SongVO> result = searchService.searchSongsByKeywords(dto);
        if (result.getRecords() == null || result.getRecords().isEmpty()) {
            return "没有找到与「%s」相关的歌曲。".formatted(keyword);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("搜索「%s」共找到 %d 首歌曲：\n".formatted(keyword, result.getTotal()));
        int i = 1;
        for (SongVO song : result.getRecords()) {
            String artists = song.getArtists() != null
                    ? song.getArtists().stream().map(a -> a.getName()).collect(Collectors.joining("/"))
                    : "未知歌手";
            sb.append("%d. [id=%d] %s — %s (专辑: %s)\n".formatted(
                    i++, song.getId(), song.getName(), artists,
                    song.getAlbum() != null ? song.getAlbum().getName() : "未知"));
        }
        return sb.toString().trim();
    }

    @Override
    @Tool(description = """
            Get today's recommended songs (30 tracks randomly picked from the most-played pool).
            Call this when the user wants to discover new music or asks 'what should I listen to'.""")
    public String getDailyRecommend() {
        List<SongVO> songs = homeService.getDailySongs();
        if (songs.isEmpty()) {
            return "今天暂时没有推荐歌曲，明天再来看看吧！";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("🎵 今日推荐 (%d 首)：\n".formatted(songs.size()));
        int i = 1;
        for (SongVO song : songs) {
            String artists = song.getArtists() != null
                    ? song.getArtists().stream().map(a -> a.getName()).collect(Collectors.joining("/"))
                    : "未知歌手";
            sb.append("%d. [id=%d] %s — %s\n".formatted(i++, song.getId(), song.getName(), artists));
        }
        return sb.toString().trim();
    }

    @Override
    @Tool(description = """
            Get the home page recommendations including curated playlists, hot artists, and new album releases.
            Call this when the user asks 'what's hot' or wants to browse recommendations.""")
    public String getHomeRecommend() {
        HomeRecommendVO vo = homeService.getHomeRecommend(null);
        StringBuilder sb = new StringBuilder();
        sb.append("🏠 XMusic 首页推荐：\n");

        if (vo.getPlaylist() != null && vo.getPlaylist().getList() != null && !vo.getPlaylist().getList().isEmpty()) {
            sb.append("\n📋 %s：\n".formatted(vo.getPlaylist().getName()));
            int i = 1;
            for (PlaylistDetailVO p : vo.getPlaylist().getList()) {
                sb.append("  %d. %s (%d首)\n".formatted(i++, p.getName(), p.getCount() != null ? p.getCount() : 0));
            }
        }

        if (vo.getArtist() != null && vo.getArtist().getList() != null && !vo.getArtist().getList().isEmpty()) {
            sb.append("\n🎤 %s：\n".formatted(vo.getArtist().getName()));
            int i = 1;
            for (ArtistVO a : vo.getArtist().getList()) {
                sb.append("  %d. %s\n".formatted(i++, a.getName()));
            }
        }

        if (vo.getAlbum() != null && vo.getAlbum().getList() != null && !vo.getAlbum().getList().isEmpty()) {
            sb.append("\n💿 %s：\n".formatted(vo.getAlbum().getName()));
            int i = 1;
            for (AlbumVO a : vo.getAlbum().getList()) {
                String artist = a.getArtists() != null ? a.getArtists() : "";
                sb.append("  %d. %s — %s\n".formatted(i++, a.getName(), artist));
            }
        }

        return sb.toString().trim();
    }

    @Override
    @Tool(description = """
            Get the current user's playlist collection.
            Requires the user to be logged in. Returns playlist names and track counts.""")
    public String getUserPlaylists(
            @ToolParam(description = "The ID of the current logged-in user") Long userId) {

        if (userId == null || userId <= 0) {
            return "你还没有登录哦，登录后就可以查看和管理你的歌单了！";
        }

        try {
            List<PlaylistDetailVO> playlists = playlistService.getUserPlaylistDetails(userId);
            if (playlists.isEmpty()) {
                return "你还没有创建任何歌单。去发现喜欢的歌曲，创建你的第一个歌单吧！";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("📋 我的歌单 (%d 个)：\n".formatted(playlists.size()));
            int i = 1;
            for (PlaylistDetailVO p : playlists) {
                sb.append("%d. %s (%d首)\n".formatted(i++, p.getName(), p.getCount() != null ? p.getCount() : 0));
            }
            return sb.toString().trim();
        } catch (Exception e) {
            log.warn("获取用户歌单失败: userId={}", userId, e);
            return "获取歌单时遇到问题，请稍后再试。";
        }
    }

    @Override
    @Tool(description = """
            Get the original lyrics (in LRC format with timestamps) for a given song ID.
            Call this when the user asks 'what are the lyrics of this song' or 'show me the lyrics'.""")
    public String getSongLyrics(
            @ToolParam(description = "The song ID to fetch lyrics for") Long songId) {

        SongLyricVO lyric = songService.getLyric(songId);
        if (lyric == null || lyric.getOriginal() == null || lyric.getOriginal().getContent() == null) {
            return "这首歌暂时没有歌词。";
        }

        String content = lyric.getOriginal().getContent();
        if (content.length() > 2000) {
            content = content.substring(0, 2000) + "\n...(歌词较长，已截断)";
        }
        return "🎵 歌词：\n" + content;
    }
}
