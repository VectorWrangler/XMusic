package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.dto.admin.SongQueryDTO;
import com.imly.xmusic.server.dto.admin.SongUpdateDTO;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongLyricVO;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.admin.ArtistSimpleVO;
import com.imly.xmusic.server.vo.admin.SongAdminVO;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 歌曲服务接口
 */
public interface SongService extends IService<Song> {
    /**
     * 批量转换并填充歌曲关联数据
     * <p>
     * 将 Song 实体列表转换为 SongVO 列表，并批量填充专辑、艺人等关联信息
     * </p>
     *
     * @param songs 歌曲实体列表
     * @return 填充后的 SongVO 列表
     */
    List<SongVO> convertAndFill(List<Song> songs);

    /**
     * 批量填充歌曲关联数据
     * <p>
     * 为已转换的 SongVO 列表批量填充专辑、艺人等关联信息
     * 采用批量查询方式，避免 N+1 性能问题
     * </p>
     *
     * @param voList 已转换的 SongVO 列表
     * @param songs  原始歌曲实体列表（用于获取关联ID）
     * @return 填充后的 SongVO 列表
     */
    List<SongVO> fillRelatedData(List<SongVO> voList, List<Song> songs);

    // ==================== 后台管理方法 ====================

    /**
     * 创建歌曲
     *
     * @param dto 歌曲创建DTO
     * @return 创建后的歌曲管理VO
     */
    SongAdminVO createSong(SongCreateDTO dto);

    /**
     * 更新歌曲
     *
     * @param id  歌曲ID
     * @param dto 歌曲更新DTO
     * @return 更新后的歌曲管理VO
     */
    SongAdminVO updateSong(Long id, SongUpdateDTO dto);

    /**
     * 分页查询歌曲（后台管理用）
     *
     * @param dto 查询参数（包含分页和筛选条件）
     * @return 分页结果
     */
    PageResult<SongAdminVO> pageQuery(SongQueryDTO dto);

    /**
     * 获取歌曲详情（后台管理用）
     *
     * @param id 歌曲ID
     * @return 歌曲管理VO
     */
    SongAdminVO getSong(Long id);

    /**
     * 删除歌曲
     *
     * @param id 歌曲ID
     */
    void deleteSong(Long id);

    // ==================== 前台展示方法 ====================

    /**
     * 获取歌曲播放URL（预签名URL）
     *
     * @param id 歌曲ID
     * @return 预签名播放URL
     */
    String getUrl(Long id);

    /**
     * 获取歌曲歌词
     *
     * @param id 歌曲ID
     * @return 歌词VO（包含原文和翻译）
     */
    SongLyricVO getLyric(Long id);

    /**
     * 更新歌曲播放次数
     */
    @Transactional
    void incrementPlayCount(Long id);

    /**
     * 根据歌曲ID获取艺人列表（带缓存）
     * @param songId 歌曲ID
     * @return 艺人简单VO列表
     */
    List<ArtistSimpleVO> getArtistsBySongId(Long songId);

    /**
     * 获取相似歌曲推荐
     * <p>
     * 基于 pgvector 余弦距离，从最相似的 5 首中随机返回 1 首。
     * </p>
     *
     * @param id 源歌曲ID
     * @return 随机选中的相似歌曲 VO
     */
    SongVO getSimilarSong(Long id);

    /**
     * 查询与指定歌曲最相似的 N 首歌曲 ID（带缓存）。
     *
     * @param songId 源歌曲ID
     * @return 相似歌曲 ID 列表（按相似度降序）
     */
    List<Long> getSimilarSongIds(Long songId);
}