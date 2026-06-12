package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.enums.ErrorCode
import com.imly.xmusic.server.common.exception.BusinessException
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.service.UploadService
import com.imly.xmusic.server.vo.admin.FileUploadUrlResponse
import com.imly.xmusic.server.vo.admin.FileVerifyResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/admin/upload")
@Tag(name = "文件上传")
class UploadController(
    private val uploadService: UploadService
) {

    @PostMapping("/{type}")
    @Operation(summary = "获取上传链接")
    fun getUploadUrl(
        @PathVariable type: String,
        @RequestParam filename: String
    ): Result<FileUploadUrlResponse> {
        if (!type.matches(Regex("audio|lyric|cover"))) {
            throw BusinessException(ErrorCode.UPLOAD_TYPE_UNSUPPORTED)
        }
        return Result.success(uploadService.getUploadUrl(type, filename))
    }

    @PostMapping("/verify")
    @Operation(summary = "验证文件是否上传成功")
    fun verifyFile(@RequestParam fileKey: String): Result<FileVerifyResponse> {
        return Result.success(uploadService.verifyFile(fileKey))
    }
}
