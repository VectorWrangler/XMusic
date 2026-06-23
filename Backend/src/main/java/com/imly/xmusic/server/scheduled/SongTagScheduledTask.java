package com.imly.xmusic.server.scheduled;

import com.imly.xmusic.server.service.SongTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SongTagScheduledTask {

    private final SongTagService songTagService;

    @Scheduled(cron = "0 0 3 * * ?")
    public void refreshSystemPlaylists() {
        log.info("定时任务：开始刷新标签歌单...");
        songTagService.refreshAll();
        log.info("定时任务：标签歌单刷新完成");
    }
}
