package com.imly.xmusic.server.converter;

import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.vo.admin.SongVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SongConverter {

    SongConverter Instance = Mappers.getMapper(SongConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "playCount", constant = "0")
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    Song toEntity(SongCreateDTO dto);

    /**
     * DTO 转 Entity（更新，只更新非空字段）
     */
//    @Mapping(target = "id", ignore = true)
//    @Mapping(target = "playCount", ignore = true)
//    @Mapping(target = "createTime", ignore = true)
//    @Mapping(target = "updateTime", ignore = true)
//    void updateEntity(@MappingTarget Song song, SongUpdateDTO dto);

    /**
     * Entity 转 VO
     */
    @Mapping(target = "audioUrl", ignore = true)
    @Mapping(target = "lyricUrl", ignore = true)
    @Mapping(target = "albumName", ignore = true)
    @Mapping(target = "artists", ignore = true)
    SongVO toVO(Song song);
}
