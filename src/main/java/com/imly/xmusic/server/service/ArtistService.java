package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.dto.admin.ArtistCreateDTO;
import com.imly.xmusic.server.dto.admin.ArtistQueryDTO;
import com.imly.xmusic.server.dto.admin.ArtistUpdateDTO;
import com.imly.xmusic.server.entity.Artist;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.admin.ArtistAdminVO;

/**
 * 艺人服务接口
 */
public interface ArtistService extends IService<Artist> {

    /**
     * 创建艺人
     *
     * @param dto 艺人创建DTO
     * @return 创建后的艺人管理VO
     */
    ArtistAdminVO createArtist(ArtistCreateDTO dto);

    /**
     * 更新艺人
     *
     * @param id  艺人ID
     * @param dto 艺人更新DTO
     * @return 更新后的艺人管理VO
     */
    ArtistAdminVO updateArtist(Long id, ArtistUpdateDTO dto);

    /**
     * 分页查询艺人（后台管理用）
     *
     * @param dto 查询参数（包含分页和筛选条件）
     * @return 分页结果
     */
    PageResult<ArtistAdminVO> pageQuery(ArtistQueryDTO dto);

    /**
     * 获取艺人详情（后台管理用）
     *
     * @param id 艺人ID
     * @return 艺人管理VO
     */
    ArtistAdminVO getArtist(Long id);

    /**
     * 删除艺人
     *
     * @param id 艺人ID
     */
    void deleteArtist(Long id);
}
