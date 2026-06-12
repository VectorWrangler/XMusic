package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.imly.xmusic.server.dto.SongSearchDTO;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.vo.SongVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SongMapper extends BaseMapper<Song> {

    @Select("SELECT audio_key FROM song WHERE id = #{id}")
    String selectAudioKeyById(@Param("id") Long id);

    @Update("UPDATE song SET play_count = play_count + 1 WHERE id = #{id}")
    void incrementPlayCount(Long id);

    /**
     * 多维搜索：按曲名、歌手名、专辑名模糊匹配
     */
    IPage<Song> searchByKeyword(Page<Song> page, @Param("keyword") String keyword);
}
