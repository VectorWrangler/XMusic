package com.imly.xmusic.server.service;

import com.imly.xmusic.server.dto.SongTagCreateDTO;
import com.imly.xmusic.server.dto.SongTagUpdateDTO;
import com.imly.xmusic.server.vo.SongTagVO;
import java.util.List;

public interface SongTagAdminService {
    List<SongTagVO> getAll();
    SongTagVO getById(Long id);
    SongTagVO create(SongTagCreateDTO dto);
    SongTagVO update(Long id, SongTagUpdateDTO dto);
    void delete(Long id);
}
