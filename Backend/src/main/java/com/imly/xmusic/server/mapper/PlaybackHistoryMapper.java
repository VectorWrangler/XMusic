package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.PlaybackHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 播放历史明细 Mapper
 */
@Mapper
public interface PlaybackHistoryMapper extends BaseMapper<PlaybackHistory> {
}
