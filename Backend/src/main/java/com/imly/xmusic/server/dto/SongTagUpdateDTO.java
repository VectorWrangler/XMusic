package com.imly.xmusic.server.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class SongTagUpdateDTO {

    @Size(max = 50)
    private String name;

    @Size(max = 500)
    private String description;

    @Min(1) @Max(200)
    private Integer songLimit;

    private Boolean enabled;
    private List<Long> seedSongIds;
}
