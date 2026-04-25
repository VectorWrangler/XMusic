// dto/SongSearchDTO.java
package com.imly.xmusic.server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "歌曲搜索请求参数")
public class SongSearchDTO extends PageDTO {

    @NotBlank(message = "搜索关键词不能为空")
    @Schema(description = "搜索关键词", example = "周杰伦")
    private String keyword;
}