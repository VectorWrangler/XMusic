package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.dto.admin.AlbumCreateDTO;
import com.imly.xmusic.server.dto.admin.AlbumQueryDTO;
import com.imly.xmusic.server.dto.admin.AlbumUpdateDTO;
import com.imly.xmusic.server.entity.Album;
import com.imly.xmusic.server.entity.AlbumArtist;
import com.imly.xmusic.server.entity.Artist;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.AlbumArtistMapper;
import com.imly.xmusic.server.mapper.AlbumMapper;
import com.imly.xmusic.server.mapper.ArtistMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.AlbumService;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.vo.AlbumDetailVO;
import com.imly.xmusic.server.vo.AlbumVO;
import com.imly.xmusic.server.vo.ImageSizeVO;
import com.imly.xmusic.server.vo.SongVO;
import com.imly.xmusic.server.vo.admin.AlbumAdminVO;
import com.imly.xmusic.server.vo.admin.ArtistSimpleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlbumServiceImpl extends ServiceImpl<AlbumMapper, Album> implements AlbumService {

    private final AlbumMapper albumMapper;
    private final AlbumArtistMapper albumArtistMapper;
    private final ArtistMapper artistMapper;
    private final SongMapper songMapper;
    private final SongService songService;
    private final S3Util s3Util;

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "album", allEntries = true)
    })
    public AlbumAdminVO createAlbum(AlbumCreateDTO dto) {
        Album album = new Album();
        album.setName(dto.getName());
        album.setCoverUrl(dto.getCoverUrl());
        this.save(album);

        if (dto.getArtistIds() != null && !dto.getArtistIds().isEmpty()) {
            batchInsertAlbumArtists(album.getId(), dto.getArtistIds());
        }

        log.info("创建专辑成功: id={}, name={}", album.getId(), album.getName());
        return toAdminAlbumVO(album);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "album", allEntries = true)
    })
    public AlbumAdminVO updateAlbum(Long id, AlbumUpdateDTO dto) {
        Album album = this.getById(id);
        if (album == null) {
            throw new BusinessException(ErrorCode.ALBUM_NOT_FOUND);
        }

        if (dto.getName() != null) {
            album.setName(dto.getName());
        }
        if (dto.getCoverUrl() != null) {
            album.setCoverUrl(dto.getCoverUrl());
        }

        this.updateById(album);

        if (dto.getArtistIds() != null) {
            LambdaQueryWrapper<AlbumArtist> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AlbumArtist::getAlbumId, id);
            albumArtistMapper.delete(wrapper);

            if (!dto.getArtistIds().isEmpty()) {
                batchInsertAlbumArtists(id, dto.getArtistIds());
            }
        }

        log.info("更新专辑成功: id={}, name={}", album.getId(), album.getName());
        return toAdminAlbumVO(album);
    }

    @Override
    public PageResult<AlbumAdminVO> pageQuery(AlbumQueryDTO dto) {
        Page<Album> page = new Page<>(dto.getCurrent(), dto.getSize());

        LambdaQueryWrapper<Album> wrapper = buildQueryWrapper(dto);
        IPage<Album> albumPage = this.page(page, wrapper);

        if (albumPage.getRecords().isEmpty()) {
            return new PageResult<>(albumPage.getCurrent(), albumPage.getSize(),
                    albumPage.getTotal(), Collections.emptyList());
        }

        List<Album> albums = albumPage.getRecords();
        Map<Long, List<ArtistSimpleVO>> artistsMap = batchLoadAlbumArtists(
                albums.stream().map(Album::getId).collect(Collectors.toList())
        );

        List<AlbumAdminVO> voList = albums.stream()
                .map(album -> toAdminAlbumVOWithBatchData(album, artistsMap))
                .collect(Collectors.toList());

        return new PageResult<>(albumPage.getCurrent(), albumPage.getSize(),
                albumPage.getTotal(), voList);
    }

    @Override
    public AlbumAdminVO getAlbum(Long id) {
        Album album = this.getById(id);
        if (album == null) {
            throw new BusinessException(ErrorCode.ALBUM_NOT_FOUND);
        }
        return toAdminAlbumVO(album);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "album", allEntries = true)
    })
    public void deleteAlbum(Long id) {
        Album album = this.getById(id);
        if (album == null) {
            throw new BusinessException(ErrorCode.ALBUM_NOT_FOUND);
        }

        LambdaQueryWrapper<AlbumArtist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlbumArtist::getAlbumId, id);
        albumArtistMapper.delete(wrapper);

        this.removeById(id);

        log.info("删除专辑成功: id={}", id);
    }

    @Override
    public List<AlbumVO> getNewAlbums(int limit) {
        LambdaQueryWrapper<Album> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Album::getCreateTime);
        wrapper.last("LIMIT " + Math.min(limit, 50));

        List<Album> albums = this.list(wrapper);
        if (albums.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量加载艺人
        List<Long> albumIds = albums.stream().map(Album::getId).collect(Collectors.toList());
        Map<Long, List<ArtistSimpleVO>> artistsMap = batchLoadAlbumArtists(albumIds);

        // 批量统计歌曲数
        Map<Long, Long> albumSongCount = batchCountAlbumSongs(albumIds);

        return albums.stream()
                .map(album -> {
                    List<ArtistSimpleVO> artists = artistsMap.getOrDefault(album.getId(), Collections.emptyList());
                    String artistNames = artists.stream()
                            .map(ArtistSimpleVO::getName)
                            .collect(Collectors.joining(" / "));

                    String coverUrl = album.getCoverUrl() != null
                            ? s3Util.generatePresignedUrl(album.getCoverUrl())
                            : null;

                    AlbumVO vo = new AlbumVO();
                    vo.setId(album.getId());
                    vo.setName(album.getName());
                    vo.setCover(coverUrl);
                    vo.setCoverSize(ImageSizeVO.empty());
                    vo.setArtists(artistNames.isEmpty() ? null : artistNames);
                    vo.setCount(albumSongCount.getOrDefault(album.getId(), 0L));
                    vo.setCreateTime(album.getCreateTime() != null
                            ? album.getCreateTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                            : null);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public AlbumDetailVO getAlbumDetail(Long id) {
        Album album = this.getById(id);
        if (album == null) {
            throw new BusinessException(ErrorCode.ALBUM_NOT_FOUND);
        }

        // 查询专辑歌曲
        LambdaQueryWrapper<Song> songWrapper = new LambdaQueryWrapper<>();
        songWrapper.eq(Song::getAlbumId, id);
        songWrapper.orderByAsc(Song::getId);
        List<Song> songs = songMapper.selectList(songWrapper);
        List<SongVO> trackVOs = songs.isEmpty()
                ? Collections.emptyList()
                : songService.convertAndFill(songs);

        // 艺人名
        List<ArtistSimpleVO> artists = getArtistsByAlbumId(id);
        String artistNames = artists.stream()
                .map(ArtistSimpleVO::getName)
                .collect(Collectors.joining(" / "));

        String coverUrl = album.getCoverUrl() != null
                ? s3Util.generatePresignedUrl(album.getCoverUrl())
                : null;

        AlbumDetailVO vo = new AlbumDetailVO();
        vo.setId(album.getId());
        vo.setName(album.getName());
        vo.setCover(coverUrl);
        vo.setCoverSize(ImageSizeVO.empty());
        vo.setArtists(artistNames.isEmpty() ? null : artistNames);
        vo.setCount((long) trackVOs.size());
        vo.setCreateTime(album.getCreateTime() != null
                ? album.getCreateTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                : null);
        vo.setTracks(trackVOs);
        return vo;
    }

    /**
     * 批量插入专辑-艺人关联
     */
    private void batchInsertAlbumArtists(Long albumId, List<Long> artistIds) {
        for (Long artistId : artistIds) {
            AlbumArtist albumArtist = new AlbumArtist();
            albumArtist.setAlbumId(albumId);
            albumArtist.setArtistId(artistId);
            albumArtistMapper.insert(albumArtist);
        }
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<Album> buildQueryWrapper(AlbumQueryDTO dto) {
        LambdaQueryWrapper<Album> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(dto.getName()), Album::getName, dto.getName());
        wrapper.orderByDesc(Album::getCreateTime);
        return wrapper;
    }

    /**
     * 转换为管理后台VO（单个查询用，逐条查艺人）
     */
    private AlbumAdminVO toAdminAlbumVO(Album album) {
        List<ArtistSimpleVO> artists = getArtistsByAlbumId(album.getId());
        String coverUrl = album.getCoverUrl() != null
                ? s3Util.generatePresignedUrl(album.getCoverUrl())
                : null;

        AlbumAdminVO vo = new AlbumAdminVO();
        vo.setId(album.getId());
        vo.setName(album.getName());
        vo.setCoverUrl(coverUrl);
        vo.setArtists(artists);
        vo.setCreateTime(album.getCreateTime());
        return vo;
    }

    /**
     * 使用批量艺人数据转换为VO
     */
    private AlbumAdminVO toAdminAlbumVOWithBatchData(Album album, Map<Long, List<ArtistSimpleVO>> artistsMap) {
        List<ArtistSimpleVO> artists = artistsMap.getOrDefault(album.getId(), Collections.emptyList());
        String coverUrl = album.getCoverUrl() != null
                ? s3Util.generatePresignedUrl(album.getCoverUrl())
                : null;

        AlbumAdminVO vo = new AlbumAdminVO();
        vo.setId(album.getId());
        vo.setName(album.getName());
        vo.setCoverUrl(coverUrl);
        vo.setArtists(artists);
        vo.setCreateTime(album.getCreateTime());
        return vo;
    }

    /**
     * 根据专辑ID获取艺人列表
     */
    private List<ArtistSimpleVO> getArtistsByAlbumId(Long albumId) {
        LambdaQueryWrapper<AlbumArtist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlbumArtist::getAlbumId, albumId);
        List<AlbumArtist> relations = albumArtistMapper.selectList(wrapper);

        if (relations.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> artistIds = relations.stream()
                .map(AlbumArtist::getArtistId)
                .collect(Collectors.toList());

        List<Artist> artists = artistMapper.selectByIds(artistIds);

        return artists.stream()
                .map(artist -> new ArtistSimpleVO(
                        artist.getId(),
                        artist.getName(),
                        artist.getAvatarUrl() != null
                                ? s3Util.generatePresignedUrl(artist.getAvatarUrl())
                                : null
                ))
                .collect(Collectors.toList());
    }

    /**
     * 批量统计各专辑的歌曲数
     */
    private Map<Long, Long> batchCountAlbumSongs(List<Long> albumIds) {
        if (albumIds == null || albumIds.isEmpty()) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Song::getAlbumId, albumIds);
        List<Song> songs = songMapper.selectList(wrapper);

        return songs.stream()
                .collect(Collectors.groupingBy(Song::getAlbumId, Collectors.counting()));
    }

    /**
     * 批量加载专辑的艺人数据
     */
    private Map<Long, List<ArtistSimpleVO>> batchLoadAlbumArtists(List<Long> albumIds) {
        if (albumIds == null || albumIds.isEmpty()) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<AlbumArtist> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AlbumArtist::getAlbumId, albumIds);
        List<AlbumArtist> relations = albumArtistMapper.selectList(wrapper);

        if (relations.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Long> artistIds = relations.stream()
                .map(AlbumArtist::getArtistId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Artist> artistMap = artistMapper.selectByIds(artistIds).stream()
                .collect(Collectors.toMap(Artist::getId, Function.identity()));

        Map<Long, List<ArtistSimpleVO>> result = new HashMap<>();
        for (AlbumArtist relation : relations) {
            Artist artist = artistMap.get(relation.getArtistId());
            if (artist != null) {
                result.computeIfAbsent(relation.getAlbumId(), k -> new ArrayList<>())
                        .add(new ArtistSimpleVO(
                                artist.getId(),
                                artist.getName(),
                                artist.getAvatarUrl() != null
                                        ? s3Util.generatePresignedUrl(artist.getAvatarUrl())
                                        : null
                        ));
            }
        }
        return result;
    }
}
