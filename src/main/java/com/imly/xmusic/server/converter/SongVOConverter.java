package com.imly.xmusic.server.converter;

import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.vo.SongVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = DateConverter.class)
public interface SongVOConverter {
    SongVOConverter INSTANCE = Mappers.getMapper(SongVOConverter.class);

    @Mapping(target = "size", source = "fileSize")
    @Mapping(target = "createTime", source = "createTime", qualifiedByName = "toTimestamp")
    @Mapping(target = "updateTime", source = "updateTime", qualifiedByName = "toTimestamp")
    SongVO toVO(Song song);
}
