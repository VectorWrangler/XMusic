package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.converter.SongConverter;
import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.dto.admin.SongQueryDTO;
import com.imly.xmusic.server.entity.Artist;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.entity.SongArtist;
import com.imly.xmusic.server.mapper.ArtistMapper;
import com.imly.xmusic.server.mapper.SongArtistMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.utils.S3Util;
import com.imly.xmusic.server.vo.PageResult;
import com.imly.xmusic.server.vo.admin.ArtistSimpleVO;
import com.imly.xmusic.server.vo.admin.SongVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SongServiceImpl extends ServiceImpl<SongMapper, Song> implements SongService {


    private final S3Util s3Util;
    private final SongArtistMapper songArtistMapper;
    private final ArtistMapper artistMapper;
    private final SongMapper songMapper;

    @Override
    @Transactional
    public SongVO createSong(SongCreateDTO dto) {
        // 1. 验证音频文件是否存在
        if (!s3Util.fileExists(dto.audioKey())) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND, dto.audioKey() + "未找到");
        }

        // 2. DTO转Entity
        Song song = SongConverter.Instance.toEntity(dto);

        this.save(song);

        if (dto.artistIds() != null && !dto.artistIds().isEmpty()) {
            for (var artistId : dto.artistIds()) {
                SongArtist songArtist = new SongArtist();
                songArtist.setSongId(song.getId());
                songArtist.setArtistId(artistId);
                songArtistMapper.insert(songArtist);
            }
        }

        log.info("创建歌曲成功: id={}, name={}", song.getId(), song.getName());

        return toSongVO(song);
    }

    @Override
    public PageResult<SongVO> pageQuery(SongQueryDTO dto) {
        // 1. 构建分页对象
        Page<Song> page = new Page<>(dto.getCurrent(), dto.getSize());

        // 2. 构建查询条件
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(dto.getName()), Song::getName, dto.getName())
                .eq(dto.getAlbumId() != null, Song::getAlbumId, dto.getAlbumId());

        // 3. 排序
        if (StringUtils.isNotBlank(dto.getOrderBy())) {
            boolean isAsc = "asc".equalsIgnoreCase(dto.getOrderDirection());

            switch (dto.getOrderBy()) {
                case "name":
                    if (isAsc) {
                        wrapper.orderByAsc(Song::getName);
                    } else {
                        wrapper.orderByDesc(Song::getName);
                    }
                    break;
                case "createTime":
                    if (isAsc) {
                        wrapper.orderByAsc(Song::getCreateTime);
                    } else {
                        wrapper.orderByDesc(Song::getCreateTime);
                    }
                    break;
                case "playCount":
                    if (isAsc) {
                        wrapper.orderByAsc(Song::getPlayCount);
                    } else {
                        wrapper.orderByDesc(Song::getPlayCount);
                    }
                    break;
                default:
                    wrapper.orderByDesc(Song::getCreateTime);
                    break;
            }

        } else {
            wrapper.orderByDesc(Song::getCreateTime);
        }

        // 4. 执行分页查询
        IPage<Song> songPage = this.page(page, wrapper);

        // 5. 转换为 VO
        List<SongVO> voList = songPage.getRecords().stream()
                .map(this::toSongVO)
                .collect(Collectors.toList());

        // 6. 返回分页结果
        return new PageResult<>(songPage.getCurrent(), songPage.getSize(),
                songPage.getTotal(), voList);
    }

    @Override
    public SongVO getSong(Long id) {
        return null;
    }

    @Override
    public String getUrl(Long id) {
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Song::getAudioKey).eq(Song::getId, id);
        String audioKey = songMapper.selectAudioKeyById(id);
        return s3Util.generatePresignedUrl(audioKey);
    }

    @Override
    public void deleteSong(Long id) {

    }

    /**
     * 转换为 SongVO
     */
    private SongVO toSongVO(Song song) {
        // 获取艺人列表
        List<ArtistSimpleVO> artists = getArtistsBySongId(song.getId());

        // 获取预签名URL
        String audioUrl = s3Util.generatePresignedUrl(song.getAudioKey());
        String lyricUrl = StringUtils.isNotBlank(song.getLyricKey())
                ? s3Util.generatePresignedUrl(song.getLyricKey())
                : null;

        // 使用 MapStruct 转换基础字段
        SongVO vo = SongConverter.Instance.toVO(song);

        // 设置需要特殊处理的字段
        vo.setArtists(artists);
        vo.setAudioUrl(audioUrl);
        vo.setLyricUrl(lyricUrl);

        return vo;
    }

    /**
     * 获取歌曲的艺人列表
     */
    private List<ArtistSimpleVO> getArtistsBySongId(Long songId) {
        // 1. 查询歌曲-艺人关联表，获取艺人ID列表
        LambdaQueryWrapper<SongArtist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongArtist::getSongId, songId);
        List<SongArtist> songArtists = songArtistMapper.selectList(wrapper);

        if (songArtists.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 获取艺人ID列表
        List<Long> artistIds = songArtists.stream()
                .map(SongArtist::getArtistId)
                .toList();

        // 3. 查询艺人信息
        List<Artist> artists = artistMapper.selectByIds(artistIds);

        // 4. 转换为 ArtistSimpleVO
        return ArtistSimpleVO.from(artists);
    }
}
