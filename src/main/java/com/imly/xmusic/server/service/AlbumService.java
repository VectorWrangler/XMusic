package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.dto.admin.AlbumCreateDTO;
import com.imly.xmusic.server.dto.admin.AlbumQueryDTO;
import com.imly.xmusic.server.dto.admin.AlbumUpdateDTO;
import com.imly.xmusic.server.entity.Album;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.AlbumDetailVO;
import com.imly.xmusic.server.vo.AlbumVO;
import com.imly.xmusic.server.vo.admin.AlbumAdminVO;

import java.util.List;

/**
 * 专辑服务接口
 */
public interface AlbumService extends IService<Album> {

    /**
     * 创建专辑
     *
     * @param dto 专辑创建DTO
     * @return 创建后的专辑管理VO
     */
    AlbumAdminVO createAlbum(AlbumCreateDTO dto);

    /**
     * 更新专辑
     *
     * @param id  专辑ID
     * @param dto 专辑更新DTO
     * @return 更新后的专辑管理VO
     */
    AlbumAdminVO updateAlbum(Long id, AlbumUpdateDTO dto);

    /**
     * 分页查询专辑（后台管理用）
     *
     * @param dto 查询参数（包含分页和筛选条件）
     * @return 分页结果
     */
    PageResult<AlbumAdminVO> pageQuery(AlbumQueryDTO dto);

    /**
     * 获取专辑详情（后台管理用）
     *
     * @param id 专辑ID
     * @return 专辑管理VO
     */
    AlbumAdminVO getAlbum(Long id);

    /**
     * 删除专辑
     *
     * @param id 专辑ID
     */
    void deleteAlbum(Long id);

    /**
     * 获取最新上架专辑（按创建时间倒序）
     *
     * @param limit 返回数量
     * @return 专辑公开VO列表
     */
    List<AlbumVO> getNewAlbums(int limit);

    /**
     * 获取专辑详情（含歌曲列表）
     *
     * @param id 专辑ID
     * @return 专辑详情VO
     */
    AlbumDetailVO getAlbumDetail(Long id);
}
