package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.UserRecentPlay;
import org.apache.ibatis.annotations.Mapper;

/**
 * 最近播放 Mapper
 */
@Mapper
public interface UserRecentPlayMapper extends BaseMapper<UserRecentPlay> {
}
