package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.constants.RedisKeys;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.dto.BatchRemoveDTO;
import com.imly.xmusic.server.dto.PageDTO;
import com.imly.xmusic.server.dto.RecordPlayDTO;
import com.imly.xmusic.server.dto.SyncProgressDTO;
import com.imly.xmusic.server.entity.PlaybackHistory;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.entity.UserRecentPlay;
import com.imly.xmusic.server.mapper.PlaybackHistoryMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.mapper.UserRecentPlayMapper;
import com.imly.xmusic.server.service.RecentPlayService;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.vo.ProgressItemVO;
import com.imly.xmusic.server.vo.RecentPlayItemVO;
import com.imly.xmusic.server.vo.SongVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 最近播放服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecentPlayServiceImpl extends ServiceImpl<UserRecentPlayMapper, UserRecentPlay>
        implements RecentPlayService {

    /** 播放时长溢出容差（毫秒） */
    private static final int DURATION_OVERFLOW_TOLERANCE_MS = 1000;

    private final PlaybackHistoryMapper playbackHistoryMapper;
    private final SongMapper songMapper;
    private final SongService songService;
    private final UserRecentPlayMapper userRecentPlayMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional
    public String recordPlay(Long userId, RecordPlayDTO dto) {
        Song song = songMapper.selectById(dto.songId());
        if (song == null) {
            throw new BusinessException(ErrorCode.SONG_NOT_FOUND);
        }

        int playDuration = dto.playDuration();
        // 允许超过总时长 1s 内的误差，超过则按播放完毕记录
        if (song.getDuration() != null && playDuration > song.getDuration() + DURATION_OVERFLOW_TOLERANCE_MS) {
            playDuration = song.getDuration();
        }

        String historyId = String.format("hist_%d_%d_%d",
                userId, dto.songId(), System.currentTimeMillis());

        PlaybackHistory history = new PlaybackHistory();
        history.setUserId(userId);
        history.setHistoryId(historyId);
        history.setSongId(dto.songId());
        history.setPlayDuration(playDuration);
        history.setSource(dto.source());
        history.setPlayTime(LocalDateTime.now());
        playbackHistoryMapper.insert(history);

        log.info("上报播放记录: userId={}, songId={}, playDuration={}", userId, dto.songId(), playDuration);
        return historyId;
    }

    @Override
    public PageResult<RecentPlayItemVO> getRecentPlayList(Long userId, PageDTO pageDTO) {
        Page<UserRecentPlay> page = new Page<>(pageDTO.getCurrent(), pageDTO.getSize());
        page = userRecentPlayMapper.selectPage(page,
                new LambdaQueryWrapper<UserRecentPlay>()
                        .eq(UserRecentPlay::getUserId, userId)
                        .orderByDesc(UserRecentPlay::getPlayTime));

        List<UserRecentPlay> records = page.getRecords();
        if (records.isEmpty()) {
            return PageResult.empty();
        }

        Map<Long, SongVO> songVOMap = loadSongVOMap(records);
        Map<Long, Integer> progressMap = loadProgressMap(userId);

        List<RecentPlayItemVO> items = records.stream()
                .map(r -> toRecentPlayItem(r, songVOMap.get(r.getSongId()),
                        progressMap.get(r.getSongId())))
                .collect(Collectors.toList());

        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), items);
    }

    @Override
    @Transactional
    public void removeSong(Long userId, Long songId) {
        int deleted = userRecentPlayMapper.delete(
                new LambdaQueryWrapper<UserRecentPlay>()
                        .eq(UserRecentPlay::getUserId, userId)
                        .eq(UserRecentPlay::getSongId, songId)
        );
        if (deleted == 0) {
            throw new BusinessException(ErrorCode.RECENT_PLAY_SONG_NOT_FOUND);
        }
        // 同步清除 Redis 中的进度
        stringRedisTemplate.opsForHash().delete(RedisKeys.RECENT_PROGRESS + userId, String.valueOf(songId));
        log.info("移除最近播放记录: userId={}, songId={}", userId, songId);
    }

    @Override
    @Transactional
    public Map<String, Integer> batchRemove(Long userId, BatchRemoveDTO dto) {
        int deleted = userRecentPlayMapper.delete(
                new LambdaQueryWrapper<UserRecentPlay>()
                        .eq(UserRecentPlay::getUserId, userId)
                        .in(UserRecentPlay::getSongId, dto.songIds())
        );
        // 同步清除 Redis 中的进度
        String key = RedisKeys.RECENT_PROGRESS + userId;
        Object[] fields = dto.songIds().stream().map(String::valueOf).toArray();
        stringRedisTemplate.opsForHash().delete(key, fields);

        log.info("批量移除最近播放记录: userId={}, count={}", userId, deleted);
        return Map.of("removedCount", deleted);
    }

    @Override
    @Transactional
    public Map<String, Integer> clearAll(Long userId) {
        int deleted = userRecentPlayMapper.delete(
                new LambdaQueryWrapper<UserRecentPlay>()
                        .eq(UserRecentPlay::getUserId, userId)
        );
        // 清除整个进度 Hash
        stringRedisTemplate.delete(RedisKeys.RECENT_PROGRESS + userId);

        log.info("清空最近播放记录: userId={}, count={}", userId, deleted);
        return Map.of("clearedCount", deleted);
    }

    @Override
    public void syncProgress(Long userId, SyncProgressDTO dto) {
        // 校验歌曲是否存在于最近播放列表
        Long count = userRecentPlayMapper.selectCount(
                new LambdaQueryWrapper<UserRecentPlay>()
                        .eq(UserRecentPlay::getUserId, userId)
                        .eq(UserRecentPlay::getSongId, dto.songId()));
        if (count == null || count == 0) {
            throw new BusinessException(ErrorCode.RECENT_PLAY_SONG_NOT_FOUND);
        }

        // 写入 Redis Hash: field=songId, value=progress
        stringRedisTemplate.opsForHash().put(
                RedisKeys.RECENT_PROGRESS + userId,
                String.valueOf(dto.songId()),
                String.valueOf(dto.progress()));

        log.info("同步播放进度: userId={}, songId={}, progress={}", userId, dto.songId(), dto.progress());
    }

    @Override
    public List<ProgressItemVO> getProgress(Long userId, int limit) {
        // 从 Redis Hash 读取所有进度数据
        Map<Object, Object> progressEntries = stringRedisTemplate.opsForHash()
                .entries(RedisKeys.RECENT_PROGRESS + userId);

        if (progressEntries.isEmpty()) {
            return Collections.emptyList();
        }

        // 解析 songId → progress
        Map<Long, Integer> progressMap = new HashMap<>();
        for (Map.Entry<Object, Object> entry : progressEntries.entrySet()) {
            try {
                Long songId = Long.valueOf(entry.getKey().toString());
                Integer progress = Integer.valueOf(entry.getValue().toString());
                progressMap.put(songId, progress);
            } catch (NumberFormatException e) {
                log.warn("Redis 进度数据格式异常: key={}", entry.getKey());
            }
        }

        // 从 DB 获取 totalDuration 和 playTime（按 playTime 排序）
        List<Long> songIds = new ArrayList<>(progressMap.keySet());
        List<UserRecentPlay> records = userRecentPlayMapper.selectList(
                new LambdaQueryWrapper<UserRecentPlay>()
                        .eq(UserRecentPlay::getUserId, userId)
                        .in(UserRecentPlay::getSongId, songIds)
                        .orderByDesc(UserRecentPlay::getPlayTime)
                        .last("LIMIT " + limit));

        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, SongVO> songVOMap = loadSongVOMap(records);

        return records.stream()
                .map(r -> {
                    SongVO song = songVOMap.get(r.getSongId());
                    Integer progress = progressMap.getOrDefault(r.getSongId(), 0);
                    return toProgressItem(r, song, progress);
                })
                .collect(Collectors.toList());
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 批量加载 SongVO，复用 SongService.convertAndFill
     */
    private Map<Long, SongVO> loadSongVOMap(List<UserRecentPlay> records) {
        List<Long> songIds = records.stream()
                .map(UserRecentPlay::getSongId)
                .distinct()
                .collect(Collectors.toList());

        List<Song> songs = songMapper.selectByIds(songIds);
        return songService.convertAndFill(songs).stream()
                .collect(Collectors.toMap(SongVO::getId, Function.identity()));
    }

    /**
     * 从 Redis 加载播放进度
     */
    private Map<Long, Integer> loadProgressMap(Long userId) {
        Map<Object, Object> entries = stringRedisTemplate.opsForHash()
                .entries(RedisKeys.RECENT_PROGRESS + userId);
        Map<Long, Integer> map = new HashMap<>();
        for (Map.Entry<Object, Object> e : entries.entrySet()) {
            try {
                map.put(Long.valueOf(e.getKey().toString()), Integer.valueOf(e.getValue().toString()));
            } catch (NumberFormatException ignored) {
            }
        }
        return map;
    }

    private RecentPlayItemVO toRecentPlayItem(UserRecentPlay r, SongVO song, Integer progress) {
        List<String> artists = song != null
                ? song.getArtists().stream().map(a -> a.name()).collect(Collectors.toList())
                : Collections.emptyList();
        String albumName = song != null && song.getAlbum() != null ? song.getAlbum().name() : null;

        return new RecentPlayItemVO(
                r.getSongId(),
                song != null ? song.getName() : null,
                artists,
                albumName,
                song != null ? song.getCover() : null,
                song != null ? song.getDuration() : null,
                progress != null ? progress : 0,
                r.getPlayCount(),
                r.getPlayTime(),
                r.getSource());
    }

    private ProgressItemVO toProgressItem(UserRecentPlay r, SongVO song, Integer progress) {
        List<String> artists = song != null
                ? song.getArtists().stream().map(a -> a.name()).collect(Collectors.toList())
                : Collections.emptyList();

        return new ProgressItemVO(
                r.getSongId(),
                song != null ? song.getName() : null,
                artists,
                song != null ? song.getCover() : null,
                progress != null ? progress : 0,
                song != null ? song.getDuration() : null,
                r.getPlayTime());
    }
}
