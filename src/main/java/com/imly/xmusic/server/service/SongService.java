package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.dto.admin.SongQueryDTO;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.vo.PageResult;
import com.imly.xmusic.server.vo.admin.SongVO;

import java.util.List;

public interface SongService extends IService<Song> {

    /**
     * 创建歌曲
     */
    SongVO createSong(SongCreateDTO dto);

    /**
     * 更新歌曲
     */
    // SongVO updateSong(Long id, SongUpdateDTO dto);

    /**
     * 分页查询歌曲
     */
    PageResult<SongVO> pageQuery(SongQueryDTO dto);

    /**
     * 获取歌曲详情
     */
    SongVO getSong(Long id);

    /**
     * 获取预签名歌曲URL
     */
    String getUrl(Long id);

    /**
     * 删除歌曲
     */
    void deleteSong(Long id);
}
