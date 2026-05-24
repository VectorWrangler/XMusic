package com.imly.xmusic.server.vo;

import com.imly.xmusic.server.dto.IdNameDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "歌曲")
public class SongVO {

    @Schema(description = "歌曲ID")
    private Long id;

    @Schema(description = "歌曲名称")
    private String name;

    @Schema(description = "歌手")
    private List<IdNameDTO> artists;

    @Schema(description = "专辑")
    private IdNameDTO album;

    @Schema(description = "封面URL")
    private String cover;

    @Schema(description = "多尺寸封面URL")
    private ImageSizeVO coverSize;

    @Schema(description = "时长（秒）")
    private Integer duration;

    @Schema(description = "原曲类型: 0-未知, 1-原曲, 2-翻唱")
    private Integer originCoverType;

    @Schema(description = "版权状态: 1-VIP歌曲, 4-购买专辑, 8-非会员可播放低音质")
    private Integer free;

    @Schema(description = "MV ID")
    private Long mv;

    @Schema(description = "是否为云盘歌曲")
    private Boolean isCloud;

    @Schema(description = "文件大小（字节）")
    private Long size;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "播放量")
    private Long playCount;
}