package com.imly.xmusic.server.service;

import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.dto.BatchRemoveDTO;
import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.dto.RecordPlayDTO;
import com.imly.xmusic.server.dto.SyncProgressDTO;
import com.imly.xmusic.server.vo.ProgressItemVO;
import com.imly.xmusic.server.vo.RecentPlayItemVO;
import com.imly.xmusic.server.vo.SongVO;

import java.util.List;
import java.util.Map;

/**
 * 最近播放服务接口
 */
public interface RecentPlayService {

    /**
     * 上报播放记录（后端校验播放时长，溢出自动钳位）
     */
    String recordPlay(Long userId, RecordPlayDTO dto);

    /**
     * 获取最近播放列表（分页）
     */
    PageResult<SongVO> getRecentPlayList(Long userId, PageDTO pageDTO);

    /**
     * 移除单首歌曲的最近播放记录
     */
    void removeSong(Long userId, Long songId);

    /**
     * 批量移除最近播放记录
     */
    Map<String, Integer> batchRemove(Long userId, BatchRemoveDTO dto);

    /**
     * 清空最近播放
     */
    Map<String, Integer> clearAll(Long userId);

    /**
     * 同步播放进度（存储到 Redis）
     */
    void syncProgress(Long userId, SyncProgressDTO dto);

    /**
     * 获取播放进度列表（从 Redis 读取）
     */
    List<ProgressItemVO> getProgress(Long userId, int limit);
}
