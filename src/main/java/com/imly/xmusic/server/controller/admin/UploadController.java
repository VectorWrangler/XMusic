package com.imly.xmusic.server.controller.admin;

import com.imly.xmusic.server.common.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.dto.R;
import com.imly.xmusic.server.service.UploadService;
import com.imly.xmusic.server.vo.admin.FileUploadUrlResponse;
import com.imly.xmusic.server.vo.admin.FileVerifyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/upload")
@RequiredArgsConstructor
@Tag(name = "文件上传")
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/{type}")
    @Operation(summary = "获取上传链接")
    public R<FileUploadUrlResponse> getUploadUrl(
            @PathVariable String type,
            @RequestParam String filename,
            @RequestParam(defaultValue = "application/octet-stream") String contentType) {

        if (!type.matches("audio|lyric|cover")) {
            throw new BusinessException(ErrorCode.UPLOAD_TYPE_UNSUPPORTED);
        }

        return R.success(uploadService.getUploadUrl(type, filename, contentType));

    }

    @PostMapping("/verify")
    @Operation(summary = "验证文件是否上传成功")
    public R<FileVerifyResponse> verifyFile(@RequestParam String fileKey) {
        return R.success(uploadService.verifyFile(fileKey));
    }

}
