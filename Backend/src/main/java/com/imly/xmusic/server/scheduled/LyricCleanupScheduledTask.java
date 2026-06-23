package com.imly.xmusic.server.scheduled;

import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.mapper.LyricMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 歌词孤儿文件清理定时任务
 * <p>
 * 每天凌晨 3 点扫描 S3 lyrics/ 目录，删除在 lyric 表中没有对应记录的文件。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LyricCleanupScheduledTask {

    private final S3Util s3Util;
    private final LyricMapper lyricMapper;

    private static final String LYRICS_PREFIX = "lyrics/";

    /**
     * 每天凌晨 3 点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanOrphanLyrics() {
        log.info("开始清理孤儿歌词文件...");

        // 1. 获取数据库中所有 lyric_key
        Set<String> dbKeys = lyricMapper.selectList(null).stream()
                .map(com.imly.xmusic.server.entity.Lyric::getLyricKey)
                .filter(key -> key != null && !key.isBlank())
                .collect(Collectors.toSet());

        log.info("数据库中有 {} 个歌词记录", dbKeys.size());

        // 2. 列出 S3 中所有 lyrics/ 下的文件
        List<S3Object> s3Objects = s3Util.listObjects(LYRICS_PREFIX);
        log.info("S3 lyrics/ 目录有 {} 个文件", s3Objects.size());

        // 3. 找出孤儿文件并删除
        int deleted = 0;
        for (S3Object obj : s3Objects) {
            if (!dbKeys.contains(obj.key())) {
                log.info("删除孤儿文件: {}", obj.key());
                s3Util.deleteFile(obj.key());
                deleted++;
            }
        }

        log.info("清理完成：删除 {} 个孤儿文件", deleted);
    }
}
