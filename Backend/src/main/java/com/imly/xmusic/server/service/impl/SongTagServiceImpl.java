package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.imly.xmusic.server.common.enums.PlaylistType;
import com.imly.xmusic.server.common.enums.music.PlaylistPrivacy;
import com.imly.xmusic.server.entity.Playlist;
import com.imly.xmusic.server.entity.SongTag;
import com.imly.xmusic.server.mapper.SongEmbeddingMapper;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.mapper.SongTagMapper;
import com.imly.xmusic.server.mapper.TagPlaylistSeedMapper;
import com.imly.xmusic.server.service.PlaylistService;
import com.imly.xmusic.server.service.SongTagService;
import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class SongTagServiceImpl implements SongTagService {

    private final PlaylistService playlistService;
    private final SongEmbeddingMapper songEmbeddingMapper;
    private final SongMapper songMapper;
    private final SongTagMapper tagMapper;
    private final TagPlaylistSeedMapper seedMapper;

    private final Map<String, Boolean> readyCache = new ConcurrentHashMap<>();
    private static final long SYSTEM_USER_ID = 1L;

    @Override
    @Async("commonAsyncExecutor")
    public void refreshAll() {
        List<SongTag> tags = tagMapper.selectList(
                new LambdaQueryWrapper<SongTag>().eq(SongTag::getEnabled, true).orderByAsc(SongTag::getId)
        );
        if (tags.isEmpty()) { log.info("没有启用的标签"); return; }
        for (SongTag tag : tags) {
            try { refreshOne(tag); readyCache.put(tag.getTag(), true); }
            catch (Exception e) { log.error("刷新标签歌单失败: tag={}", tag.getTag(), e); }
        }
    }

    @Override
    public List<PlaylistDetailVO> getSystemPlaylists() {
        List<PlaylistDetailVO> result = new ArrayList<>();
        List<SongTag> tags = tagMapper.selectList(new LambdaQueryWrapper<SongTag>().eq(SongTag::getEnabled, true));
        for (SongTag tag : tags) {
            try {
                Playlist pl = playlistService.getOne(new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getType, PlaylistType.SYSTEM).eq(Playlist::getTag, tag.getTag()));
                if (pl != null) result.add(playlistService.getPlaylistDetail(pl.getId(), SYSTEM_USER_ID));
            } catch (Exception e) { log.warn("获取系统歌单失败: tag={}", tag.getTag(), e); }
        }
        return result;
    }

    @Override
    public boolean isReady() {
        List<SongTag> tags = tagMapper.selectList(new LambdaQueryWrapper<SongTag>().eq(SongTag::getEnabled, true));
        return tags.isEmpty() || tags.stream().allMatch(t -> readyCache.getOrDefault(t.getTag(), false));
    }

    @Transactional
    public void refreshOne(SongTag tag) {
        log.info("刷新标签歌单: tag={}", tag.getTag());
        Playlist playlist = playlistService.getOne(new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getType, PlaylistType.SYSTEM).eq(Playlist::getTag, tag.getTag()));
        if (playlist == null) {
            playlist = new Playlist();
            playlist.setUserId(SYSTEM_USER_ID);
            playlist.setName(tag.getName());
            playlist.setDescription(tag.getDescription() != null ? tag.getDescription() : "系统自动生成的" + tag.getName() + "歌单，每日更新");
            playlist.setPrivacy(PlaylistPrivacy.PUBLIC);
            playlist.setType(PlaylistType.SYSTEM);
            playlist.setTag(tag.getTag());
            playlistService.save(playlist);
        }
        Long pid = playlist.getId();
        List<Long> existingIds = playlistService.getIds(pid);
        List<Long> seedIds = seedMapper.findSongIdsByTagId(tag.getId());
        int limit = tag.getSongLimit() != null ? tag.getSongLimit() : 50;
        List<Long> similarIds = Collections.emptyList();
        if (!seedIds.isEmpty()) {
            try { similarIds = songEmbeddingMapper.findSimilarSongIdsBatch(seedIds, limit); }
            catch (Exception e) { log.warn("向量查询失败", e); }
        }
        List<Long> allIds = new ArrayList<>(similarIds);
        if (allIds.size() < limit) {
            int need = limit - allIds.size();
            List<Long> exclude = new ArrayList<>(seedIds); exclude.addAll(allIds);
            try { allIds.addAll(songMapper.selectRandomSongIds(exclude, need)); }
            catch (Exception e) { log.warn("随机补充失败", e); }
        }
        if (!existingIds.isEmpty()) playlistService.removeSongsFromPlaylist(pid, existingIds);
        if (!allIds.isEmpty()) playlistService.addSongsToPlaylist(pid, allIds);
        try { playlistService.updateCoverFromFirstSong(pid); }
        catch (Exception e) { log.warn("更新封面失败", e); }
        playlistService.evictAllPlaylistSongsCache(pid);
        playlistService.evictPlaylistPreviewSongsCache(pid);
        playlistService.evictPlaylistDetailCache(pid);
        log.info("标签歌单刷新完成: tag={}, 歌曲数={}", tag.getTag(), allIds.size());
    }
}
