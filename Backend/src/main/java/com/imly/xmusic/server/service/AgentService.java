package com.imly.xmusic.server.service;

/** Agent 工具服务接口：将搜索、推荐、歌单、歌词等业务能力暴露为 LLM 可调用的 Tool */
public interface AgentService {

    String searchSongs(String keyword, Integer size);

    String getDailyRecommend();

    String getHomeRecommend();

    String getUserPlaylists(Long userId);

    String getSongLyrics(Long songId);
}
