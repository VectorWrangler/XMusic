package com.imly.xmusic.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.imly.xmusic.server.entity.SongEmbedding;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 歌曲特征向量 Mapper
 */
@Mapper
public interface SongEmbeddingMapper extends BaseMapper<SongEmbedding> {

    /**
     * 查询与指定歌曲最相似的 N 首歌曲 ID（余弦距离）。
     * 使用 pgvector <=> 操作符，排除自身。
     *
     * @param songId 源歌曲 ID
     * @param limit  返回数量上限
     * @return 相似歌曲 ID 列表（按相似度降序）
     */
    List<Long> findSimilarSongIds(@Param("songId") Long songId, @Param("limit") int limit);
}
