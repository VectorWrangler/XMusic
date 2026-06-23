package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.enums.music.LyricFormat;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.music.LyricType;
import com.imly.xmusic.server.converter.SongConverter;
import com.imly.xmusic.server.converter.SongVOConverter;
import com.imly.xmusic.server.dto.IdNameDTO;
import com.imly.xmusic.server.dto.admin.SongCreateDTO;
import com.imly.xmusic.server.dto.admin.SongQueryDTO;
import com.imly.xmusic.server.dto.admin.SongUpdateDTO;
import com.imly.xmusic.server.entity.*;
import com.imly.xmusic.server.mapper.*;
import com.imly.xmusic.server.common.client.EmbeddingServiceClient;
import com.imly.xmusic.server.service.ImageService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 歌曲服务实现类
 * 提供歌曲的增删改查、批量填充关联数据、歌词查询等功能
 */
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
    private final ImageService imageService;
    private final SongEmbeddingMapper songEmbeddingMapper;
    private final EmbeddingServiceClient embeddingServiceClient;

    @Lazy
    @Autowired
    private SongService self;


    /**
     * 转换并填充歌曲关联数据
     * @param songs 歌曲实体列表
     * @return 填充后的歌曲VO列表
     */
    @Override
    public List<SongVO> convertAndFill(List<Song> songs) {
        if (songs == null || songs.isEmpty()) {
            return Collections.emptyList();
        }

        List<SongVO> voList = songs.stream()
                .map(SongVOConverter.INSTANCE::toVO)
                .collect(Collectors.toList());

        return fillRelatedData(voList, songs);
    }

    /**
     * 批量填充歌曲关联数据（专辑、艺人等）
     * @param voList 歌曲VO列表
     * @param songs 歌曲实体列表
     * @return 填充后的歌曲VO列表
     */
    @Override
    public List<SongVO> fillRelatedData(List<SongVO> voList, List<Song> songs) {
        if (voList == null || voList.isEmpty()) {
            return voList;
        }

        SongRelatedDataLoader dataLoader = new SongRelatedDataLoader(songs);

        for (int i = 0; i < voList.size(); i++) {
            SongVO vo = voList.get(i);
            Song song = songs.get(i);
            dataLoader.fill(vo, song);
        }

        return voList;
    }

    /**
     * 歌曲关联数据批量加载器（内部类）
     * 一次性加载所有需要的数据，避免N+1查询问题
     */
    private class SongRelatedDataLoader {
        private final Map<Long, Album> albumMap;
        private final Map<Long, List<IdNameDTO>> songArtistsMap;

        /**
         * 构造函数，批量加载专辑和艺人数据
         * @param songs 歌曲列表
         */
        public SongRelatedDataLoader(List<Song> songs) {
            List<Long> albumIds = songs.stream()
                    .map(Song::getAlbumId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            List<Long> songIds = songs.stream()
                    .map(Song::getId)
                    .collect(Collectors.toList());

            this.albumMap = batchGetAlbums(albumIds);
            this.songArtistsMap = batchGetSongArtistsWithCache(songIds);
        }

        /**
         * 填充单个歌曲VO的关联数据
         * @param vo 歌曲VO
         * @param song 歌曲实体
         */
        public void fill(SongVO vo, Song song) {
            Album album = albumMap.get(song.getAlbumId());
            if (album != null) {
                vo.setAlbum(new IdNameDTO(album.getId(), album.getName()));
                vo.setCover(s3Util.generatePresignedUrl(album.getCoverUrl()));
                vo.setCoverSize(imageService.getImageSizes(album.getCoverUrl()));
            }

            List<IdNameDTO> artists = songArtistsMap.get(song.getId());
            vo.setArtists(artists != null ? artists : Collections.emptyList());

            setDefaultValues(vo, song);
        }

        /**
         * 设置默认值
         * @param vo 歌曲VO
         * @param song 歌曲实体
         */
        private void setDefaultValues(SongVO vo, Song song) {
            vo.setFree(vo.getFree() == null ? 0 : vo.getFree());
            vo.setOriginCoverType(vo.getOriginCoverType() == null ? 0 : vo.getOriginCoverType());
            vo.setPlayCount(vo.getPlayCount() == null ? 0L : vo.getPlayCount());
            vo.setSize(vo.getSize() == null ? 0L : vo.getSize());
            vo.setMv(vo.getMv() == null ? 0L : vo.getMv());
            vo.setCloud(song.getAudioKey() != null && song.getAudioKey().startsWith("cloud:"));
        }
    }

    /**
     * 批量获取歌曲艺人信息（带缓存）- 新增方法
     * @param songIds 歌曲ID列表
     * @return 歌曲ID到IdNameDTO列表的映射
     */
    private Map<Long, List<IdNameDTO>> batchGetSongArtistsWithCache(List<Long> songIds) {
        if (songIds == null || songIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, List<IdNameDTO>> result = new HashMap<>();
        List<Long> uncachedIds = new ArrayList<>();

        // 先从缓存获取
        for (Long songId : songIds) {
            try {
                List<ArtistSimpleVO> cachedArtists = self.getArtistsBySongId(songId);
                if (cachedArtists != null && !cachedArtists.isEmpty()) {
                    // 转换为 IdNameDTO
                    List<IdNameDTO> artists = cachedArtists.stream()
                            .map(artist -> new IdNameDTO(artist.getId(), artist.getName()))
                            .collect(Collectors.toList());
                    result.put(songId, artists);
                } else {
                    uncachedIds.add(songId);
                }
            } catch (Exception e) {
                log.warn("从缓存获取艺人失败: songId={}", songId, e);
                uncachedIds.add(songId);
            }
        }

        // 批量查询未命中的（使用原有的批量查询方法）
        if (!uncachedIds.isEmpty()) {
            Map<Long, List<IdNameDTO>> batchResult = batchGetSongArtists(uncachedIds);
            result.putAll(batchResult);

            // 注意：batchGetSongArtists 查询的结果不会自动进入 @Cacheable 缓存
            // 所以需要手动触发缓存，或者接受这些查询结果不被缓存
            // 由于是预览歌曲只有前3首，未命中的情况很少，可以接受
            log.debug("批量查询未缓存的歌曲艺人: uncachedCount={}", uncachedIds.size());
        }

        return result;
    }

    /**
     * 更新歌曲
     * @param id  歌曲ID
     * @param dto 歌曲更新DTO
     * @return 更新后的歌曲管理VO
     */
    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "song", key = "#id"),
            @CacheEvict(value = "songArtists", key = "#id"),
            @CacheEvict(value = "album", allEntries = true)
    })
    public SongAdminVO updateSong(Long id, SongUpdateDTO dto) {
        Song song = this.getById(id);
        if (song == null) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }

        if (dto.getAudioKey() != null && !dto.getAudioKey().equals(song.getAudioKey())) {
            if (!s3Util.fileExists(dto.getAudioKey())) {
                throw new BusinessException(ErrorCode.FILE_NOT_FOUND, dto.getAudioKey() + "未找到");
            }
            song.setAudioKey(dto.getAudioKey());
        }

        if (dto.getName() != null) song.setName(dto.getName());
        if (dto.getAlbumId() != null) song.setAlbumId(dto.getAlbumId());
        if (dto.getFileSize() != null) song.setFileSize(dto.getFileSize());
        if (dto.getDuration() != null) song.setDuration(dto.getDuration());
        if (dto.getMv() != null) song.setMv(dto.getMv());

        this.updateById(song);

        if (dto.getArtistIds() != null) {
            LambdaQueryWrapper<SongArtist> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SongArtist::getSongId, id);
            songArtistMapper.delete(wrapper);

            if (!dto.getArtistIds().isEmpty()) {
                batchInsertSongArtists(id, dto.getArtistIds());
            }
        }

        // 更新歌词（S3文件Key + 纯文本）
        if (dto.getLyricKey() != null || dto.getLyricText() != null) {
            saveLyric(id, dto.getLyricKey(), dto.getLyricFormat(), dto.getLyricText());
        }

        log.info("更新歌曲成功: id={}, name={}", song.getId(), song.getName());
        return toAdminSongVO(song);
    }

    /**
     * 创建歌曲
     * @param dto 歌曲创建DTO
     * @return 创建后的歌曲管理VO
     */
    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "song", key = "#result.id", condition = "#result != null"),
            @CacheEvict(value = "songArtists", key = "#result.id", condition = "#result != null"),
            @CacheEvict(value = "album", allEntries = true)
    })
    public SongAdminVO createSong(SongCreateDTO dto) {
        if (!s3Util.fileExists(dto.getAudioKey())) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND, dto.getAudioKey() + "未找到");
        }

        Song song = SongConverter.INSTANCE.toEntity(dto);
        this.save(song);

        if (dto.getArtistIds() != null && !dto.getArtistIds().isEmpty()) {
            batchInsertSongArtists(song.getId(), dto.getArtistIds());
        }

        // 保存歌词（S3文件Key + 纯文本）
        if (StringUtils.isNotBlank(dto.getLyricKey())) {
            saveLyric(song.getId(), dto.getLyricKey(), dto.getLyricFormat(), dto.getLyricText());
        }

        log.info("创建歌曲成功: id={}, name={}", song.getId(), song.getName());
        return toAdminSongVO(song);
    }

    /**
     * 保存歌词：S3文件Key存入 lyric_key，纯文本存入 content_text
     * 已存在则更新，不存在则新增
     */
    private void saveLyric(Long songId, String lyricKey, String lyricFormat, String lyricText) {
        LambdaQueryWrapper<Lyric> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Lyric::getSongId, songId)
               .eq(Lyric::getType, LyricType.ORIGINAL);
        Lyric existing = lyricMapper.selectOne(wrapper);

        if (existing != null) {
            if (lyricKey != null) existing.setLyricKey(lyricKey);
            if (lyricFormat != null) existing.setFormat(LyricFormat.fromCode(lyricFormat));
            if (lyricText != null) existing.setContentText(lyricText);
            lyricMapper.updateById(existing);
        } else {
            Lyric lyric = new Lyric();
            lyric.setSongId(songId);
            lyric.setType(LyricType.ORIGINAL);
            lyric.setLyricKey(lyricKey);
            lyric.setFormat(LyricFormat.fromCode(lyricFormat != null ? lyricFormat : "lrc"));
            lyric.setContentText(lyricText);
            lyricMapper.insert(lyric);
        }
    }

    /**
     * 批量插入歌曲艺人关联
     * @param songId 歌曲ID
     * @param artistIds 艺人ID列表
     */
    private void batchInsertSongArtists(Long songId, List<Long> artistIds) {
        for (Long artistId : artistIds) {
            SongArtist songArtist = new SongArtist();
            songArtist.setSongId(songId);
            songArtist.setArtistId(artistId);
            songArtistMapper.insert(songArtist);
        }
    }

    /**
     * 分页查询歌曲（管理后台用）
     * @param dto 查询条件DTO
     * @return 分页结果
     */
    @Override
    public PageResult<SongAdminVO> pageQuery(SongQueryDTO dto) {
        Page<Song> page = new Page<>(dto.getCurrent(), dto.getSize());

        LambdaQueryWrapper<Song> wrapper = buildQueryWrapper(dto);
        IPage<Song> songPage = this.page(page, wrapper);

        if (songPage.getRecords().isEmpty()) {
            return new PageResult<>(songPage.getCurrent(), songPage.getSize(),
                    songPage.getTotal(), Collections.emptyList());
        }

        List<Song> songs = songPage.getRecords();
        BatchData batchData = loadBatchData(songs);

        List<SongAdminVO> voList = songs.stream()
                .map(song -> toAdminSongVOWithBatchData(song, batchData))
                .collect(Collectors.toList());

        return new PageResult<>(songPage.getCurrent(), songPage.getSize(),
                songPage.getTotal(), voList);
    }

    /**
     * 批量数据容器（用于分页查询）
     * @param artistsMap 歌曲ID到艺人列表的映射
     * @param albumNameMap 专辑ID到专辑名称的映射
     */
    private record BatchData(
            Map<Long, List<ArtistSimpleVO>> artistsMap,
            Map<Long, String> albumNameMap
    ) {}

    /**
     * 加载分页数据的批量信息
     * @param songs 歌曲列表
     * @return 批量数据容器
     */
    private BatchData loadBatchData(List<Song> songs) {
        List<Long> songIds = songs.stream().map(Song::getId).collect(Collectors.toList());
        List<Long> albumIds = songs.stream()
                .map(Song::getAlbumId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, List<ArtistSimpleVO>> artistsMap = batchGetSongArtistsSimple(songIds);
        Map<Long, String> albumNameMap = batchGetAlbumNames(albumIds);

        return new BatchData(artistsMap, albumNameMap);
    }

    /**
     * 构建查询条件包装器
     * @param dto 查询条件DTO
     * @return 查询包装器
     */
    private LambdaQueryWrapper<Song> buildQueryWrapper(SongQueryDTO dto) {
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(dto.getName()), Song::getName, dto.getName())
                .eq(dto.getAlbumId() != null, Song::getAlbumId, dto.getAlbumId());

        applyOrderBy(wrapper, dto);
        return wrapper;
    }

    /**
     * 应用排序条件
     * @param wrapper 查询包装器
     * @param dto 查询条件DTO
     */
    private void applyOrderBy(LambdaQueryWrapper<Song> wrapper, SongQueryDTO dto) {
        if (StringUtils.isBlank(dto.getOrderBy())) {
            wrapper.orderByDesc(Song::getCreateTime);
            return;
        }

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
        }
    }

    /**
     * 获取歌曲详情（管理后台用）
     * @param id 歌曲ID
     * @return 歌曲管理VO
     */
    @Override
    public SongAdminVO getSong(Long id) {
        Song song = this.getById(id);
        if (song == null) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }
        return toAdminSongVO(song);
    }

    /**
     * 删除歌曲
     * @param id 歌曲ID
     */
    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "song", key = "#id"),
            @CacheEvict(value = "songArtists", key = "#id"),
            @CacheEvict(value = "lyric", key = "#id"),
            @CacheEvict(value = "album", allEntries = true)
    })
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

    /**
     * 获取歌曲播放URL
     * @param id 歌曲ID
     * @return 预签名的播放URL
     */
    @Override
    @Cacheable(value = "songUrl", key = "#id", unless = "#result == null")
    public String getUrl(Long id) {
        String audioKey = songMapper.selectAudioKeyById(id);
        if (StringUtils.isBlank(audioKey)) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }
        return s3Util.generatePresignedUrl(audioKey);
    }

    /**
     * 获取歌曲歌词
     * @param id 歌曲ID
     * @return 歌词VO（包含原文和翻译）
     */
    @Override
    @Cacheable(value = "lyric", key = "#id", unless = "#result == null")
    public SongLyricVO getLyric(Long id) {
        List<Lyric> lyrics = lyricMapper.selectBySongId(id);

        LyricContentVO original = null;
        LyricContentVO translated = null;

        for (Lyric lyric : lyrics) {
            // 从 S3 读取歌词原始内容
            String content = loadLyricContent(lyric);

            if (LyricType.ORIGINAL.equals(lyric.getType())) {
                original = new LyricContentVO(lyric.getFormat(), content);
            } else if (LyricType.TRANSLATED.equals(lyric.getType())) {
                translated = new LyricContentVO(lyric.getFormat(), content);
            }
        }

        return new SongLyricVO(original, translated);
    }

    /**
     * 从 S3 加载歌词原始内容（带时间戳的原始格式）
     */
    private String loadLyricContent(Lyric lyric) {
        if (StringUtils.isNotBlank(lyric.getLyricKey())) {
            try {
                return s3Util.readFileContent(lyric.getLyricKey());
            } catch (Exception e) {
                log.warn("从S3读取歌词失败: lyricKey={}", lyric.getLyricKey(), e);
            }
        }
        // 降级：返回数据库中的纯文本
        return lyric.getContentText();
    }

    /**
     * 更新歌曲播放次数
     */
    @Transactional
    @CacheEvict(value = "song", key = "#id")
    @Override
    public void incrementPlayCount(Long id) {
        songMapper.incrementPlayCount(id);
        log.info("增加歌曲播放次数: id={}", id);
    }

    /**
     * 获取相似歌曲推荐
     * <p>
     * 基于 pgvector 余弦距离，从最相似的 5 首中随机返回 1 首。
     * 若无向量数据，异步触发向量生成，同时 fallback 到随机推荐。
     * </p>
     *
     * @param id 源歌曲ID
     * @return 随机选中的相似歌曲 VO
     */
    @Override
    public SongVO getSimilarSong(Long id) {
        // 1. 校验歌曲存在
        Song sourceSong = this.getById(id);
        if (sourceSong == null) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }

        // 2. 查询 top 5 相似歌曲 ID（带缓存，通过代理调用以触发 @Cacheable）
        List<Long> similarIds = self.getSimilarSongIds(id);

        Long pickedId;
        if (similarIds.isEmpty()) {
            // 无向量：异步触发生成 + fallback 随机推荐
            log.info("相似推荐: songId={} 无特征向量，fallback 随机推荐", id);
            embeddingServiceClient.triggerEmbeddingGeneration(id);
            pickedId = getRandomSongId(id);
        } else {
            // 有向量：从 top 5 中随机选 1 首
            pickedId = similarIds.get(new Random().nextInt(similarIds.size()));
            log.info("相似推荐: songId={} → picked={} (candidates={})", id, pickedId, similarIds);
        }

        // 3. 加载完整歌曲信息
        Song pickedSong = this.getById(pickedId);
        if (pickedSong == null) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }

        List<SongVO> voList = convertAndFill(List.of(pickedSong));
        return voList.getFirst();
    }

    /**
     * 随机获取一首歌曲 ID（排除自身）。
     */
    private Long getRandomSongId(Long excludeId) {
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Song::getId, excludeId)
               .last("ORDER BY RANDOM() LIMIT 1");
        Song song = songMapper.selectOne(wrapper);
        if (song == null) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }
        return song.getId();
    }

    /**
     * 查询与指定歌曲最相似的 N 首歌曲 ID（带缓存）。
     * 无向量时返回空列表而非抛异常，由调用方 fallback。
     */
    @Override
    @Cacheable(value = "similarSongs", key = "#songId", unless = "#result == null")
    public List<Long> getSimilarSongIds(Long songId) {
        List<Long> similarIds = songEmbeddingMapper.findSimilarSongIds(songId, 5);
        if (similarIds == null) {
            similarIds = Collections.emptyList();
        }
        log.debug("相似歌曲查询: songId={} → top5={}", songId, similarIds);
        return similarIds;
    }

    /**
     * 转换为管理后台VO
     * @param song 歌曲实体
     * @return 歌曲管理VO
     */
    private SongAdminVO toAdminSongVO(Song song) {
        List<ArtistSimpleVO> artists = self.getArtistsBySongId(song.getId());
        String albumName = albumMapper.selectAlbumNameById(song.getAlbumId());
        String audioUrl = s3Util.generatePresignedUrl(song.getAudioKey());

        SongAdminVO vo = SongConverter.INSTANCE.toAdminVO(song);
        vo.setArtists(artists);
        vo.setAlbumName(albumName);
        vo.setAudioUrl(audioUrl);

        return vo;
    }

    /**
     * 使用批量数据转换为管理后台VO
     * @param song 歌曲实体
     * @param batchData 批量数据容器
     * @return 歌曲管理VO
     */
    private SongAdminVO toAdminSongVOWithBatchData(Song song, BatchData batchData) {
        List<ArtistSimpleVO> artists = batchData.artistsMap().getOrDefault(song.getId(), Collections.emptyList());
        String albumName = batchData.albumNameMap().get(song.getAlbumId());
        String audioUrl = s3Util.generatePresignedUrl(song.getAudioKey());

        SongAdminVO vo = SongConverter.INSTANCE.toAdminVO(song);
        vo.setArtists(artists);
        vo.setAlbumName(albumName);
        vo.setAudioUrl(audioUrl);

        return vo;
    }

    /**
     * 根据歌曲ID获取艺人列表（带缓存）
     * @param songId 歌曲ID
     * @return 艺人简单VO列表
     */
    @Override
    @Cacheable(value = "songArtists", key = "#songId", unless = "#result == null || #result.isEmpty()")
    public List<ArtistSimpleVO> getArtistsBySongId(Long songId) {
        log.info(">>> 缓存未命中，从数据库查询歌曲艺人: songId={}", songId);

        LambdaQueryWrapper<SongArtist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongArtist::getSongId, songId);
        List<SongArtist> songArtists = songArtistMapper.selectList(wrapper);

        if (songArtists.isEmpty()) {
            log.info("歌曲没有关联艺人: songId={}", songId);
            return Collections.emptyList();
        }

        List<Long> artistIds = songArtists.stream()
                .map(SongArtist::getArtistId)
                .collect(Collectors.toList());

        List<Artist> artists = artistMapper.selectByIds(artistIds);

        List<ArtistSimpleVO> result = artists.stream()
                .map(artist -> new ArtistSimpleVO(
                        artist.getId(),
                        artist.getName(),
                        s3Util.generatePresignedUrl(artist.getAvatarUrl())
                ))
                .collect(Collectors.toList());

        log.info("查询到 {} 个艺人: songId={}", result.size(), songId);
        return result;
    }

    /**
     * 泛型方法：批量查询歌曲的艺人信息并转换为指定类型
     * @param songIds 歌曲ID列表
     * @param mapper 转换函数
     * @param <T> 目标类型
     * @return 歌曲ID到目标类型列表的映射
     */
    private <T> Map<Long, List<T>> batchGetSongArtistsMap(List<Long> songIds, Function<Artist, T> mapper) {
        if (songIds == null || songIds.isEmpty()) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<SongArtist> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SongArtist::getSongId, songIds);
        List<SongArtist> relations = songArtistMapper.selectList(wrapper);

        if (relations.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Long> artistIds = relations.stream()
                .map(SongArtist::getArtistId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Artist> artistMap = artistMapper.selectByIds(artistIds).stream()
                .collect(Collectors.toMap(Artist::getId, Function.identity()));

        Map<Long, List<T>> result = new HashMap<>();
        for (SongArtist relation : relations) {
            Artist artist = artistMap.get(relation.getArtistId());
            if (artist != null) {
                result.computeIfAbsent(relation.getSongId(), k -> new ArrayList<>())
                        .add(mapper.apply(artist));
            }
        }
        return result;
    }

    /**
     * 批量查询歌曲的艺人信息（返回IdNameDTO）
     * @param songIds 歌曲ID列表
     * @return 歌曲ID到IdNameDTO列表的映射
     */
    private Map<Long, List<IdNameDTO>> batchGetSongArtists(List<Long> songIds) {
        return batchGetSongArtistsMap(songIds, artist -> new IdNameDTO(artist.getId(), artist.getName()));
    }

    /**
     * 批量查询歌曲的艺人信息（返回ArtistSimpleVO，带头像预签名URL）
     * @param songIds 歌曲ID列表
     * @return 歌曲ID到ArtistSimpleVO列表的映射
     */
    private Map<Long, List<ArtistSimpleVO>> batchGetSongArtistsSimple(List<Long> songIds) {
        return batchGetSongArtistsMap(songIds, artist -> new ArtistSimpleVO(
                artist.getId(),
                artist.getName(),
                s3Util.generatePresignedUrl(artist.getAvatarUrl())
        ));
    }

    /**
     * 批量查询专辑信息
     * @param albumIds 专辑ID列表
     * @return 专辑ID到专辑实体的映射
     */
    private Map<Long, Album> batchGetAlbums(List<Long> albumIds) {
        if (albumIds == null || albumIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return albumMapper.selectByIds(albumIds).stream()
                .collect(Collectors.toMap(Album::getId, Function.identity()));
    }

    /**
     * 批量查询专辑名称
     * @param albumIds 专辑ID列表
     * @return 专辑ID到专辑名称的映射
     */
    private Map<Long, String> batchGetAlbumNames(List<Long> albumIds) {
        if (albumIds == null || albumIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return albumMapper.selectByIds(albumIds).stream()
                .collect(Collectors.toMap(Album::getId, Album::getName));
    }
}