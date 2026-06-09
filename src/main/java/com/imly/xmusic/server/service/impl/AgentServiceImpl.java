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
 * Agent 工具服务实现。
 * <p>
 * 将 XMusic 现有业务能力包装为 Agent 可调用的 Tool，注册到 Spring AI 的
 * {@link org.springframework.ai.chat.client.ChatClient} 中供 LLM 自动调用。
 * </p>
 *
 * <h3>文档分层约定</h3>
 * <ul>
 *   <li><b>Javadoc（本注释）</b> — 中文，面向开发人员，描述实现细节和业务逻辑。</li>
 *   <li><b>{@code @Tool(description)}</b> — 英文，面向 LLM，描述工具用途和调用时机。</li>
 *   <li><b>返回值</b> — 中文，面向终端用户，是 LLM 直接展示给用户的内容。</li>
 * </ul>
 *
 * <h3>线程安全</h3>
 * <p>
 * 本类为无状态单例（{@code @Service}），所有方法内部状态仅来自方法参数和注入的 Service。
 * 注入的 Service（SearchService、HomeService 等）自身由 Spring 管理，并发安全由下层保证。
 * </p>
 *
 * <h3>返回值设计</h3>
 * <p>
 * 所有 Tool 方法返回纯文本字符串而非 JSON 对象，原因：
 * </p>
 * <ol>
 *   <li>减少 LLM 解析 JSON 的 token 消耗和出错概率。</li>
 *   <li>文本摘要已包含用户关心的信息（歌名、歌手、ID），够用且简洁。</li>
 *   <li>如需结构化数据（如前端展示列表），后续版本可通过独立 API 提供。</li>
 * </ol>
 *
 * @author XMusic Team
 * @see com.imly.xmusic.server.service.AgentService
 * @see com.imly.xmusic.server.common.config.AgentConfig
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final SearchService searchService;
    private final HomeService homeService;
    private final PlaylistService playlistService;
    private final SongService songService;

    // ==================== 搜索歌曲 ====================

    /**
     * 搜索歌曲。
     * <p>
     * 按关键词匹配歌名、歌手名、专辑名，调用 {@link SearchService#searchSongsByKeywords}
     * 执行数据库模糊搜索（通过 MyBatis Mapper 的 SQL LIKE 实现）。
     * 搜索结果最多返回 20 条，即使 LLM 传入更大的值也会被截断。
     * </p>
     *
     * @param keyword 搜索关键词
     * @param size    期望返回数量（1-20，超出取 20，null 取默认 10）
     * @return 格式化的搜索结果，含歌曲 ID、歌名、歌手、专辑
     */
    @Override
    @Tool(description = "Search songs by keyword (matches against song name, artist name, album name). "
            + "Returns a list of matching songs with ID, title, artist, and album info.")
    public String searchSongs(
            @ToolParam(description = "Search keyword, e.g. a song title, artist name, or album name") String keyword,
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

    // ==================== 每日推荐 ====================

    /**
     * 获取今日推荐歌曲。
     * <p>
     * 从曲库中随机选取 30 首歌曲。结果由 {@code @Cacheable("dailySongs")} 按当天日期缓存，
     * 同一天内多次调用不会重复查询数据库。缓存由 Redis 管理，次日自动过期。
     * </p>
     *
     * @return 格式化的每日推荐列表，含歌曲 ID、歌名、歌手
     */
    @Override
    @Tool(description = "Get today's recommended songs (30 tracks randomly picked from the most-played pool). "
            + "Call this when the user wants to discover new music or asks 'what should I listen to'.")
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

    // ==================== 首页推荐 ====================

    /**
     * 获取首页聚合推荐。
     * <p>
     * 一次调用返回三个维度的推荐数据：
     * </p>
     * <ul>
     *   <li>推荐歌单 — 调用 {@link PlaylistService#getUserPlaylistDetails}（userId=null 时返回空）</li>
     *   <li>热门歌手 — 调用 {@link ArtistService#getTopArtists(int)} 取前 6 名</li>
     *   <li>新碟上架 — 调用 {@link AlbumService#getNewAlbums(int)} 取最新 6 张</li>
     * </ul>
     * <p>
     * userId 暂传 null（未登录用户的公共推荐），后续可通过上下文参数传入登录用户 ID
     * 以获取个性化歌单推荐。
     * </p>
     *
     * @return 格式化的首页推荐摘要
     */
    @Override
    @Tool(description = "Get the home page recommendations including curated playlists, hot artists, and new album releases. "
            + "Call this when the user asks 'what's hot' or wants to browse recommendations.")
    public String getHomeRecommend() {
        HomeRecommendVO vo = homeService.getHomeRecommend(null);
        StringBuilder sb = new StringBuilder();
        sb.append("🏠 XMusic 首页推荐：\n");

        // Playlists
        if (vo.getPlaylist() != null && vo.getPlaylist().getList() != null && !vo.getPlaylist().getList().isEmpty()) {
            sb.append("\n📋 %s：\n".formatted(vo.getPlaylist().getName()));
            int i = 1;
            for (PlaylistDetailVO p : vo.getPlaylist().getList()) {
                sb.append("  %d. %s (%d首)\n".formatted(i++, p.getName(), p.getCount() != null ? p.getCount() : 0));
            }
        }

        // Artists
        if (vo.getArtist() != null && vo.getArtist().getList() != null && !vo.getArtist().getList().isEmpty()) {
            sb.append("\n🎤 %s：\n".formatted(vo.getArtist().getName()));
            int i = 1;
            for (ArtistVO a : vo.getArtist().getList()) {
                sb.append("  %d. %s\n".formatted(i++, a.getName()));
            }
        }

        // Albums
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

    // ==================== 我的歌单 ====================

    /**
     * 获取当前用户的歌单列表。
     * <p>
     * userId 来自 Controller 通过 {@code spec.param("userId", uid)} 注入到 Prompt 上下文，
     * Spring AI 框架在调用 Tool 时自动按参数名匹配注入。
     * </p>
     * <p>
     * 未登录（userId=null 或 ≤0）时直接返回提示，不查询数据库。
     * 用户无歌单时返回引导提示。
     * </p>
     *
     * @param userId 当前登录用户 ID（由 Spring AI 从 Prompt 上下文自动注入）
     * @return 格式化的歌单列表，每个歌单显示名称和歌曲数量
     */
    @Override
    @Tool(description = "Get the current user's playlist collection. "
            + "Requires the user to be logged in. Returns playlist names and track counts.")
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

    // ==================== 歌词 ====================

    /**
     * 获取歌曲原文歌词。
     * <p>
     * 从 {@code lyric} 表查询，取 {@code type=original} 的记录。
     * 歌词内容为 LRC 格式（含时间戳），当前不做时间戳清洗，直接返回原始内容。
     * 超过 2000 个字符时截断并附加提示，防止单个 Tool 调用返回过多数据撑爆 LLM 上下文窗口。
     * </p>
     *
     * @param songId 歌曲 ID
     * @return LRC 歌词文本，前 2000 字符
     */
    @Override
    @Tool(description = "Get the original lyrics (in LRC format with timestamps) for a given song ID. "
            + "Call this when the user asks 'what are the lyrics of this song' or 'show me the lyrics'.")
    public String getSongLyrics(
            @ToolParam(description = "The song ID to fetch lyrics for") Long songId) {

        SongLyricVO lyric = songService.getLyric(songId);
        if (lyric == null || lyric.getOriginal() == null || lyric.getOriginal().getContent() == null) {
            return "这首歌暂时没有歌词。";
        }

        String content = lyric.getOriginal().getContent();
        // Truncate long lyrics to avoid context blowout
        if (content.length() > 2000) {
            content = content.substring(0, 2000) + "\n...(歌词较长，已截断)";
        }
        return "🎵 歌词：\n" + content;
    }
}
