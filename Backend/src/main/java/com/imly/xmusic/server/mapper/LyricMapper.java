package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.Lyric;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LyricMapper extends BaseMapper<Lyric> {

    @Select("""
    SELECT type, format, lyric_key, content_text FROM lyric
    WHERE song_id = #{songId} AND type IN ('original', 'translated')
    """)
    List<Lyric> selectBySongId(@Param("songId") Long songId);

}
