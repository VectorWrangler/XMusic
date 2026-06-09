package com.imly.xmusic.server.service;

/**
 * Agent 工具服务接口。
 * <p>
 * 将 XMusic 现有业务能力（搜索、推荐、歌单、歌词等）包装为 Agent 可调用的 Tool，
 * 通过 Spring AI 的 {@code @Tool} 注解自动注册到 {@link org.springframework.ai.chat.client.ChatClient}。
 * </p>
 *
 * <h3>设计约定</h3>
 * <ul>
 *   <li>每个方法返回 {@link String}：这不是标准 API 返回值，而是直接给 LLM 阅读的文本摘要。</li>
 *   <li>{@code @Tool} 注解只放在实现类上，接口保持干净，避免框架注解污染契约。</li>
 *   <li>方法签名中不暴露实体/VO 类型，所有参数都是简单类型或 DTO，确保 LLM 能正确生成调用参数。</li>
 * </ul>
 *
 * @author XMusic Team
 * @see com.imly.xmusic.server.service.impl.AgentServiceImpl
 */
public interface AgentService {

    /**
     * 按关键词搜索歌曲。
     * <p>
     * 同时匹配歌名、歌手名、专辑名三个维度，返回分页结果。
     * 工具内部将关键词透传给 {@link SearchService#searchSongsByKeywords} 并格式化为摘要文本。
     * </p>
     *
     * @param keyword 搜索关键词（不可为空，由 LLM 从用户消息中提取）
     * @param size    期望返回数量（1-20，默认 10；LLM 未指定时传 null 走默认值）
     * @return 格式化后的搜索结果摘要，无结果时返回提示语
     */
    String searchSongs(String keyword, Integer size);

    /**
     * 获取今日推荐歌曲。
     * <p>
     * 从曲库中随机选取 30 首高播放量歌曲，结果由 Redis 按天缓存。
     * 工具内部调用 {@link HomeService#getDailySongs()} 并格式化为列表文本。
     * </p>
     *
     * @return 格式化后的今日推荐列表
     */
    String getDailyRecommend();

    /**
     * 获取首页聚合推荐内容。
     * <p>
     * 同时返回三个维度的推荐：推荐歌单、热门歌手（Top 6）、新碟上架（最新 6 张）。
     * 工具内部调用 {@link HomeService#getHomeRecommend(Long)}（userId=null 表示未登录用户）。
     * </p>
     *
     * @return 格式化后的首页推荐摘要，包含歌单名、歌手名、专辑名
     */
    String getHomeRecommend();

    /**
     * 获取当前用户的歌单列表。
     * <p>
     * 只有已登录用户才有歌单数据。未登录或歌单为空时返回中文提示。
     * 工具内部调用 {@link PlaylistService#getUserPlaylistDetails(Long)}。
     * </p>
     *
     * @param userId 当前登录用户 ID（由 Controller 从 SecurityContext 注入，也可由 LLM 从上下文传递）
     * @return 格式化后的歌单列表，或提示用户登录
     */
    String getUserPlaylists(Long userId);

    /**
     * 根据歌曲 ID 获取原文歌词。
     * <p>
     * 歌词以 LRC 格式返回（含时间戳），超过 2000 字符自动截断以防上下文溢出。
     * 工具内部调用 {@link SongService#getLyric(Long)}。
     * </p>
     *
     * @param songId 歌曲 ID（通常由 LLM 从之前的搜索结果中提取）
     * @return 格式化后的歌词文本，无歌词时返回提示
     */
    String getSongLyrics(Long songId);
}
