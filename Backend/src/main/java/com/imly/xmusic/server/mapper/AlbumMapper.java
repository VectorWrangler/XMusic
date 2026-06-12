package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.Album;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AlbumMapper extends BaseMapper<Album> {

    @Select("SELECT name FROM album WHERE id = #{albumId}")
    String selectAlbumNameById(@Param("albumId") Long albumId);
}
