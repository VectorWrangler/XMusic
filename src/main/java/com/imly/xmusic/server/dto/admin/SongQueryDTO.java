package com.imly.xmusic.server.dto.admin;

import com.imly.xmusic.server.dto.PageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "歌曲查询请求")
public class SongQueryDTO extends PageDTO {
    @Schema(description = "歌曲名称")
    private String name;

    @Schema(description = "艺人ID")
    private Long artistId;

    @Schema(description = "专辑ID")
    private Long albumId;

    @Schema(description = "关键词（搜索歌名、歌词）")
    private String keyword;
}
