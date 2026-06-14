package com.imly.xmusic.server.service;

import com.imly.xmusic.server.vo.playlist.PlaylistDetailVO;

import java.util.List;

public interface SongTagService {
    void refreshAll();
    List<PlaylistDetailVO> getSystemPlaylists();
    boolean isReady();
}
