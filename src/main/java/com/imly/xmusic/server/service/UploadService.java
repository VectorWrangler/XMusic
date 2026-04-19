package com.imly.xmusic.server.service;

import com.imly.xmusic.server.vo.admin.FileUploadUrlResponse;
import com.imly.xmusic.server.vo.admin.FileVerifyResponse;

public interface UploadService {

    /**
     * 获取文件上传预签名URL
     * @param prefix 文件前缀（audio/lyric/cover）
     * @param filename 原始文件名
     * @param contentType 内容类型
     */
    FileUploadUrlResponse getUploadUrl(String prefix, String filename, String contentType);

    /**
     * 验证文件是否上传成功
     */
    FileVerifyResponse verifyFile(String fileKey);

}
