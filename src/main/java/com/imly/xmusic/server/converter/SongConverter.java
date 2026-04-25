package com.imly.xmusic.server.converter;

import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.admin.SongAdminVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(
        uses = DateConverter.class,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SongConverter {

    SongConverter INSTANCE = Mappers.getMapper(SongConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "playCount", constant = "0")
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    Song toEntity(SongCreateDTO dto);

    /**
     * Entity 转 VO
     */
    @Mapping(target = "audioUrl", ignore = true)
    @Mapping(target = "albumName", ignore = true)
    @Mapping(target = "artists", ignore = true)
    SongAdminVO toAdminVO(Song song);
}
