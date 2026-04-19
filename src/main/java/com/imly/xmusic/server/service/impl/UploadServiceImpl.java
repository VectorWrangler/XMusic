package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.service.UploadService;
import com.imly.xmusic.server.utils.S3Util;
import com.imly.xmusic.server.vo.admin.FileUploadUrlResponse;
import com.imly.xmusic.server.vo.admin.FileVerifyResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {
    private final S3Util s3Util;

    @Override
    public FileUploadUrlResponse getUploadUrl(String prefix, String filename) {
        String extension = filename.substring(filename.lastIndexOf("."));
        String fileKey = prefix + "/" + UUID.randomUUID() + extension;
        String contentType = getContentType(extension);

        String uploadUrl = s3Util.generatePresignedUploadUrl(fileKey, 30, TimeUnit.MINUTES);
        String accessUrl = s3Util.generatePresignedUrl(fileKey, 1, TimeUnit.HOURS);

        return new FileUploadUrlResponse(fileKey, uploadUrl, accessUrl, 30 * 60L);
    }

    @Override
    public FileVerifyResponse verifyFile(String fileKey) {
        boolean exists = s3Util.fileExists(fileKey);

        if (!exists) {
            return new FileVerifyResponse(false, null, null, null);
        }

        HeadObjectResponse metadata = s3Util.getFileMetadata(fileKey);

        return new FileVerifyResponse(
                true,
                metadata.contentLength() / 1024,
                metadata.contentType(),
                metadata.lastModified()
        );
    }

    private String getContentType(String extension) {
        switch (extension) {
            case "mp3" -> {
                return "audio/mpeg";
            }
            case "flac" -> {
                return "audio/flac";
            }
            case "lrc" -> {
                return "text/plain";
            }
            case "jpg", "jpeg" -> {
                return "image/jpeg";
            }
            case "png" -> {
                return "image/png";
            }
            default -> {
                return "application/octet-stream";
            }
        }
    }
}
