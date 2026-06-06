package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.dto.admin.ArtistCreateDTO;
import com.imly.xmusic.server.dto.admin.ArtistQueryDTO;
import com.imly.xmusic.server.dto.admin.ArtistUpdateDTO;
import com.imly.xmusic.server.entity.AlbumArtist;
import com.imly.xmusic.server.entity.Artist;
import com.imly.xmusic.server.entity.SongArtist;
import com.imly.xmusic.server.mapper.AlbumArtistMapper;
import com.imly.xmusic.server.mapper.ArtistMapper;
import com.imly.xmusic.server.mapper.SongArtistMapper;
import com.imly.xmusic.server.service.ArtistService;
import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.vo.admin.ArtistAdminVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArtistServiceImpl extends ServiceImpl<ArtistMapper, Artist> implements ArtistService {

    private final ArtistMapper artistMapper;
    private final SongArtistMapper songArtistMapper;
    private final AlbumArtistMapper albumArtistMapper;
    private final S3Util s3Util;

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "songArtists", allEntries = true)
    })
    public ArtistAdminVO createArtist(ArtistCreateDTO dto) {
        Artist artist = new Artist();
        artist.setName(dto.getName());
        artist.setAvatarUrl(dto.getAvatarUrl());
        artist.setIntro(dto.getIntro());
        this.save(artist);

        log.info("创建艺人成功: id={}, name={}", artist.getId(), artist.getName());
        return toAdminArtistVO(artist);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "songArtists", allEntries = true)
    })
    public ArtistAdminVO updateArtist(Long id, ArtistUpdateDTO dto) {
        Artist artist = this.getById(id);
        if (artist == null) {
            throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
        }

        if (dto.getName() != null) {
            artist.setName(dto.getName());
        }
        if (dto.getAvatarUrl() != null) {
            artist.setAvatarUrl(dto.getAvatarUrl());
        }
        if (dto.getIntro() != null) {
            artist.setIntro(dto.getIntro());
        }

        this.updateById(artist);

        log.info("更新艺人成功: id={}, name={}", artist.getId(), artist.getName());
        return toAdminArtistVO(artist);
    }

    @Override
    public PageResult<ArtistAdminVO> pageQuery(ArtistQueryDTO dto) {
        Page<Artist> page = new Page<>(dto.getCurrent(), dto.getSize());

        LambdaQueryWrapper<Artist> wrapper = buildQueryWrapper(dto);
        IPage<Artist> artistPage = this.page(page, wrapper);

        if (artistPage.getRecords().isEmpty()) {
            return new PageResult<>(artistPage.getCurrent(), artistPage.getSize(),
                    artistPage.getTotal(), Collections.emptyList());
        }

        List<ArtistAdminVO> voList = artistPage.getRecords().stream()
                .map(this::toAdminArtistVO)
                .collect(Collectors.toList());

        return new PageResult<>(artistPage.getCurrent(), artistPage.getSize(),
                artistPage.getTotal(), voList);
    }

    @Override
    public ArtistAdminVO getArtist(Long id) {
        Artist artist = this.getById(id);
        if (artist == null) {
            throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
        }
        return toAdminArtistVO(artist);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "songArtists", allEntries = true)
    })
    public void deleteArtist(Long id) {
        Artist artist = this.getById(id);
        if (artist == null) {
            throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
        }

        // 清理关联表
        LambdaQueryWrapper<SongArtist> songWrapper = new LambdaQueryWrapper<>();
        songWrapper.eq(SongArtist::getArtistId, id);
        songArtistMapper.delete(songWrapper);

        LambdaQueryWrapper<AlbumArtist> albumWrapper = new LambdaQueryWrapper<>();
        albumWrapper.eq(AlbumArtist::getArtistId, id);
        albumArtistMapper.delete(albumWrapper);

        this.removeById(id);

        log.info("删除艺人成功: id={}", id);
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<Artist> buildQueryWrapper(ArtistQueryDTO dto) {
        LambdaQueryWrapper<Artist> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(dto.getName()), Artist::getName, dto.getName());
        wrapper.orderByDesc(Artist::getCreateTime);
        return wrapper;
    }

    /**
     * 转换为管理后台VO
     */
    private ArtistAdminVO toAdminArtistVO(Artist artist) {
        String avatarUrl = artist.getAvatarUrl() != null
                ? s3Util.generatePresignedUrl(artist.getAvatarUrl())
                : null;

        ArtistAdminVO vo = new ArtistAdminVO();
        vo.setId(artist.getId());
        vo.setName(artist.getName());
        vo.setAvatarUrl(avatarUrl);
        vo.setIntro(artist.getIntro());
        vo.setCreateTime(artist.getCreateTime());
        return vo;
    }
}
