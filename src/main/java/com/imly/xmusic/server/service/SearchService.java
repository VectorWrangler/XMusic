package com.imly.xmusic.server.service;

import com.imly.xmusic.server.dto.SongSearchDTO;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongVO;

public interface SearchService {
    /**
     * 根据关键词搜索歌曲（分页）
     * @param searchDTO 搜索参数（包含关键词和分页信息）
     * @return 分页结果
     */
    PageResult<SongVO> searchSongsByKeywords(SongSearchDTO searchDTO);
}
