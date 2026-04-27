package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.PlaylistSong;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlaylistSongMapper extends BaseMapper<PlaylistSong> {
}
