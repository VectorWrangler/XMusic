package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.imly.xmusic.server.dto.SongTagCreateDTO;
import com.imly.xmusic.server.dto.SongTagUpdateDTO;
import com.imly.xmusic.server.entity.SongTag;
import com.imly.xmusic.server.entity.TagPlaylistSeed;
import com.imly.xmusic.server.mapper.SongTagMapper;
import com.imly.xmusic.server.mapper.TagPlaylistSeedMapper;
import com.imly.xmusic.server.service.SongTagAdminService;
import com.imly.xmusic.server.vo.SongTagVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SongTagAdminServiceImpl implements SongTagAdminService {

    private final SongTagMapper tagMapper;
    private final TagPlaylistSeedMapper seedMapper;

    @Override
    public List<SongTagVO> getAll() {
        return tagMapper.selectList(new LambdaQueryWrapper<SongTag>().orderByAsc(SongTag::getId))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public SongTagVO getById(Long id) {
        SongTag tag = tagMapper.selectById(id);
        return tag != null ? toVO(tag) : null;
    }

    @Override
    @Transactional
    public SongTagVO create(SongTagCreateDTO dto) {
        SongTag tag = new SongTag();
        tag.setTag(dto.getTag());
        tag.setName(dto.getName());
        tag.setDescription(dto.getDescription() != null ? dto.getDescription() : "");
        tag.setSongLimit(dto.getSongLimit() != null ? dto.getSongLimit() : 50);
        tag.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        tagMapper.insert(tag);
        if (dto.getSeedSongIds() != null && !dto.getSeedSongIds().isEmpty()) {
            saveSeeds(tag.getId(), dto.getSeedSongIds());
        }
        log.info("创建标签: id={}, tag={}, name={}", tag.getId(), tag.getTag(), tag.getName());
        return toVO(tag);
    }

    @Override
    @Transactional
    public SongTagVO update(Long id, SongTagUpdateDTO dto) {
        SongTag tag = tagMapper.selectById(id);
        if (tag == null) throw new RuntimeException("标签不存在: id=" + id);
        if (dto.getName() != null) tag.setName(dto.getName());
        if (dto.getDescription() != null) tag.setDescription(dto.getDescription());
        if (dto.getSongLimit() != null) tag.setSongLimit(dto.getSongLimit());
        if (dto.getEnabled() != null) tag.setEnabled(dto.getEnabled());
        tagMapper.updateById(tag);
        if (dto.getSeedSongIds() != null) {
            seedMapper.delete(new LambdaQueryWrapper<TagPlaylistSeed>().eq(TagPlaylistSeed::getTagId, id));
            if (!dto.getSeedSongIds().isEmpty()) saveSeeds(id, dto.getSeedSongIds());
        }
        return toVO(tag);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        tagMapper.deleteById(id);
    }

    private void saveSeeds(Long tagId, List<Long> songIds) {
        for (int i = 0; i < songIds.size(); i++) {
            TagPlaylistSeed seed = new TagPlaylistSeed();
            seed.setTagId(tagId);
            seed.setSongId(songIds.get(i));
            seed.setSortOrder(i);
            seedMapper.insert(seed);
        }
    }

    private SongTagVO toVO(SongTag tag) {
        SongTagVO vo = new SongTagVO();
        vo.setId(tag.getId());
        vo.setTag(tag.getTag());
        vo.setName(tag.getName());
        vo.setDescription(tag.getDescription());
        vo.setSongLimit(tag.getSongLimit());
        vo.setEnabled(tag.getEnabled());
        vo.setCreateTime(tag.getCreateTime() != null ? tag.getCreateTime().toInstant(ZoneOffset.UTC).toEpochMilli() : null);
        vo.setUpdateTime(tag.getUpdateTime() != null ? tag.getUpdateTime().toInstant(ZoneOffset.UTC).toEpochMilli() : null);
        List<Long> seedIds = seedMapper.findSongIdsByTagId(tag.getId());
        vo.setSeedSongIds(seedIds != null ? seedIds : Collections.emptyList());
        return vo;
    }
}
