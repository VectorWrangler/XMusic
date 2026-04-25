package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.imly.xmusic.server.converter.SongConverter;
import com.imly.xmusic.server.converter.SongVOConverter;
import com.imly.xmusic.server.dto.SongSearchDTO;
import com.imly.xmusic.server.entity.Song;
import com.imly.xmusic.server.mapper.SongMapper;
import com.imly.xmusic.server.service.SearchService;
import com.imly.xmusic.server.service.SongService;
import com.imly.xmusic.server.vo.PageResult;
import com.imly.xmusic.server.vo.SongVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {
    private final SongMapper songMapper;
    private final SongService songService;

    @Override
    public PageResult<SongVO> searchByKeyword(SongSearchDTO searchDTO) {

        // 分页查询歌曲
        Page<Song> page = new Page<>(searchDTO.getCurrent(), searchDTO.getSize());
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Song::getName, searchDTO.getKeyword());
        IPage<Song> songPage = songMapper.selectPage(page, wrapper);

        if (songPage.getRecords() == null || songPage.getRecords().isEmpty()) {
            return PageResult.empty();
        }

        // 批量填充关联数据
        List<SongVO> voList = songService.convertAndFill(songPage.getRecords());

        // 返回分页结果
        return new PageResult<>(
                songPage.getCurrent(),
                songPage.getSize(),
                songPage.getTotal(),
                voList
        );
    }
}
