package com.imly.xmusic.server.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class SongTagCreateDTO {

    @NotBlank(message = "标签标识不能为空")
    @Size(max = 30)
    private String tag;

    @NotBlank(message = "标签名称不能为空")
    @Size(max = 50)
    private String name;

    @Size(max = 500)
    private String description;

    @Min(1) @Max(200)
    private Integer songLimit;

    private Boolean enabled;
    private List<Long> seedSongIds;
}
