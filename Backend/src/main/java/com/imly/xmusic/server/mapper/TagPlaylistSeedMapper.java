package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.TagPlaylistSeed;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TagPlaylistSeedMapper extends BaseMapper<TagPlaylistSeed> {
    List<Long> findSongIdsByTagId(@Param("tagId") Long tagId);
}
