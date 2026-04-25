package com.imly.xmusic.server.dto.admin;

import com.imly.xmusic.server.dto.PageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;



    @Data
    @EqualsAndHashCode(callSuper = true)
    public class UserQueryDTO extends PageDTO {
        @Schema(description = "用户名")
        private String username;

        @Schema(description = "昵称")
        private String nickname;

        @Schema(description = "邮箱")
        private String email;

        @Schema(description = "用户状态")
        private String status;
    }

