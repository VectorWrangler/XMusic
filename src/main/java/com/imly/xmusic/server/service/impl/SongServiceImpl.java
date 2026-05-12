package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.music.LyricType;
import com.imly.xmusic.server.converter.SongConverter;
import com.imly.xmusic.server.converter.SongVOConverter;
import com.imly.xmusic.server.dto.IdNameDTO;
import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.dto.admin.SongQueryDTO;
import com.imly.xmusic.server.entity.*;
import com.imly.xmusic.server.mapper.*;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.vo.LyricContentVO;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SongLyricVO;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.admin.ArtistSimpleVO;
import com.imly.xmusic.server.vo.admin.SongAdminVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SongServiceImpl extends ServiceImpl<SongMapper, Song> implements SongService {

    private final S3Util s3Util;
    private final SongArtistMapper songArtistMapper;
    private final ArtistMapper artistMapper;
    private final SongMapper songMapper;
    private final AlbumMapper albumMapper;
    private final LyricMapper lyricMapper;

    // ==================== 批量填充方法 ====================

    @Override
    public List<SongVO> convertAndFill(List<Song> songs) {
        if (songs == null || songs.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 基础转换
        List<SongVO> voList = songs.stream()
                .map(SongVOConverter.INSTANCE::toVO)
                .collect(Collectors.toList());

        // 2. 批量填充关联数据
        return fillRelatedData(voList, songs);
    }

    @Override
    public List<SongVO> fillRelatedData(List<SongVO> voList, List<Song> songs) {
        if (voList == null || voList.isEmpty()) {
            return voList;
        }

        // 1. 批量查询专辑信息
        List<Long> albumIds = songs.stream()
                .map(Song::getAlbumId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Album> albumMap = new HashMap<>();
        if (!albumIds.isEmpty()) {
            albumMap = albumMapper.selectByIds(albumIds).stream()
                    .collect(Collectors.toMap(Album::getId, Function.identity()));
        }

        // 2. 批量查询歌曲-艺人关联
        List<Long> songIds = songs.stream()
                .map(Song::getId)
                .collect(Collectors.toList());

        List<SongArtist> relations = Collections.emptyList();
        if (!songIds.isEmpty()) {
            LambdaQueryWrapper<SongArtist> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(SongArtist::getSongId, songIds);
            relations = songArtistMapper.selectList(wrapper);
        }

        // 3. 批量查询艺人信息
        List<Long> artistIds = relations.stream()
                .map(SongArtist::getArtistId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Artist> artistMap = new HashMap<>();
        if (!artistIds.isEmpty()) {
            artistMap = artistMapper.selectByIds(artistIds).stream()
                    .collect(Collectors.toMap(Artist::getId, Function.identity()));
        }

        // 4. 构建歌曲ID -> 艺人列表映射（List<IdNameDTO>）
        Map<Long, List<IdNameDTO>> songArtistsMap = new HashMap<>();
        for (SongArtist relation : relations) {
            Artist artist = artistMap.get(relation.getArtistId());
            if (artist != null) {
                songArtistsMap.computeIfAbsent(relation.getSongId(), k -> new ArrayList<>())
                        .add(new IdNameDTO(artist.getId(), artist.getName()));
            }
        }

        // 5. 为每个 VO 填充数据
        for (int i = 0; i < voList.size(); i++) {
            SongVO vo = voList.get(i);
            Song song = songs.get(i);

            // 填充专辑信息
            Album album = albumMap.get(song.getAlbumId());
            if (album != null) {
                vo.setAlbum(new IdNameDTO(album.getId(), album.getName()));
                vo.setCover(s3Util.generatePresignedUrl(album.getCoverUrl()));
            }

            // 填充艺人列表（所有艺人）
            List<IdNameDTO> artists = songArtistsMap.get(song.getId());
            vo.setArtists(artists != null ? artists : Collections.emptyList());

            // 设置默认值
            vo.setFree(vo.getFree() == null ? 0 : vo.getFree());
            vo.setOriginCoverType(vo.getOriginCoverType() == null ? 0 : vo.getOriginCoverType());
            vo.setPlayCount(vo.getPlayCount() == null ? 0L : vo.getPlayCount());
            vo.setSize(vo.getSize() == null ? 0L : vo.getSize());
            vo.setMv(vo.getMv() == null ? 0L : vo.getMv());
            vo.setIsCloud(song.getAudioKey() != null && song.getAudioKey().startsWith("cloud:"));
        }

        return voList;
    }

    @Override
    @Transactional
    public SongAdminVO createSong(SongCreateDTO dto) {
        if (!s3Util.fileExists(dto.audioKey())) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND, dto.audioKey() + "未找到");
        }

        Song song = SongConverter.INSTANCE.toEntity(dto);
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
        return toAdminSongVO(song);
    }

    @Override
    public PageResult<SongAdminVO> pageQuery(SongQueryDTO dto) {
        Page<Song> page = new Page<>(dto.getCurrent(), dto.getSize());

        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(dto.getName()), Song::getName, dto.getName())
                .eq(dto.getAlbumId() != null, Song::getAlbumId, dto.getAlbumId());

        if (StringUtils.isNotBlank(dto.getOrderBy())) {
            boolean isAsc = "asc".equalsIgnoreCase(dto.getOrderDirection());
            switch (dto.getOrderBy()) {
                case "name":
                    if (isAsc) wrapper.orderByAsc(Song::getName);
                    else wrapper.orderByDesc(Song::getName);
                    break;
                case "createTime":
                    if (isAsc) wrapper.orderByAsc(Song::getCreateTime);
                    else wrapper.orderByDesc(Song::getCreateTime);
                    break;
                case "playCount":
                    if (isAsc) wrapper.orderByAsc(Song::getPlayCount);
                    else wrapper.orderByDesc(Song::getPlayCount);
                    break;
                default:
                    wrapper.orderByDesc(Song::getCreateTime);
                    break;
            }
        } else {
            wrapper.orderByDesc(Song::getCreateTime);
        }

        IPage<Song> songPage = this.page(page, wrapper);

        List<SongAdminVO> voList = songPage.getRecords().stream()
                .map(this::toAdminSongVO)
                .collect(Collectors.toList());

        return new PageResult<>(songPage.getCurrent(), songPage.getSize(),
                songPage.getTotal(), voList);
    }

    @Override
    public SongAdminVO getSong(Long id) {
        Song song = this.getById(id);
        if (song == null) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }
        return toAdminSongVO(song);
    }

    @Override
    @Transactional
    public void deleteSong(Long id) {
        LambdaQueryWrapper<SongArtist> songArtistWrapper = new LambdaQueryWrapper<>();
        songArtistWrapper.eq(SongArtist::getSongId, id);
        songArtistMapper.delete(songArtistWrapper);

        LambdaQueryWrapper<Lyric> lyricWrapper = new LambdaQueryWrapper<>();
        lyricWrapper.eq(Lyric::getSongId, id);
        lyricMapper.delete(lyricWrapper);

        boolean success = this.removeById(id);
        if (!success) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }

        log.info("删除歌曲成功: id={}", id);
    }

    @Override
    public String getUrl(Long id) {
        String audioKey = songMapper.selectAudioKeyById(id);
        if (StringUtils.isBlank(audioKey)) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }
        return s3Util.generatePresignedUrl(audioKey);
    }

    @Override
    @Cacheable(value = "lyric", key = "#id")
    public SongLyricVO getLyric(Long id) {
        List<Lyric> lyrics = lyricMapper.selectBySongId(id);

        LyricContentVO original = null;
        LyricContentVO translated = null;

        for (Lyric lyric : lyrics) {
            if (LyricType.ORIGINAL.equals(lyric.getType())) {
                original = new LyricContentVO(lyric.getFormat(), lyric.getContent());
            } else if (LyricType.TRANSLATED.equals(lyric.getType())) {
                translated = new LyricContentVO(lyric.getFormat(), lyric.getContent());
            }
        }

        return new SongLyricVO(original, translated);
    }

    // ==================== 私有辅助方法 ====================

    private SongAdminVO toAdminSongVO(Song song) {
        List<ArtistSimpleVO> artists = getArtistsBySongId(song.getId());
        String albumName = albumMapper.selectAlbumNameById(song.getAlbumId());
        String audioUrl = s3Util.generatePresignedUrl(song.getAudioKey());

        SongAdminVO vo = SongConverter.INSTANCE.toAdminVO(song);
        vo.setArtists(artists);
        vo.setAlbumName(albumName);
        vo.setAudioUrl(audioUrl);

        return vo;
    }

    private List<ArtistSimpleVO> getArtistsBySongId(Long songId) {
        LambdaQueryWrapper<SongArtist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongArtist::getSongId, songId);
        List<SongArtist> songArtists = songArtistMapper.selectList(wrapper);

        if (songArtists.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> artistIds = songArtists.stream()
                .map(SongArtist::getArtistId)
                .collect(Collectors.toList());

        List<Artist> artists = artistMapper.selectByIds(artistIds);

        // 手动创建 VO 并生成预签名 URL
        return artists.stream()
                .map(artist -> new ArtistSimpleVO(
                        artist.getId(),
                        artist.getName(),
                        s3Util.generatePresignedUrl(artist.getAvatarUrl())
                ))
                .collect(Collectors.toList());
    }
}