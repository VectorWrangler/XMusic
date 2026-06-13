package com.imly.xmusic.server.common.utils;

import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.config.S3Properties;
import com.imly.xmusic.server.common.enums.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class S3Util {
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final S3Properties s3Properties;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    /**
     * 上传文件（MultipartFile）
     * @param file 文件
     * @param fileName 文件名（如果为null则自动生成）
     * @return 文件在S3中的key
     */
    public String uploadFile(MultipartFile file, String fileName) {
        try {
            String objectKey = (fileName != null && !fileName.isEmpty())
                    ? fileName
                    : generateFileName(file.getOriginalFilename());
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();
            s3Client.putObject(request,
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
            log.info("上传成功：{}", objectKey);
            return objectKey;
        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage());
            throw new BusinessException(ErrorCode.UPLOAD_ERROR);
        }
    }

    /**
     * 上传文件（InputStream）
     * @param inputStream 输入流
     * @param fileName 文件名
     * @param contentType 内容类型
     * @param contentLength 内容长度
     * @return 文件在S3中的key
     */
    public String uploadFile(InputStream inputStream, String fileName,
                             String contentType, long contentLength) {
        String objectKey = generateFileName(fileName);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType(contentType)
                .contentLength(contentLength)
                .build();

        s3Client.putObject(request, RequestBody.fromInputStream(inputStream, contentLength));
        log.info("文件上传成功: {}", objectKey);
        return objectKey;
    }

    /**
     * 上传字节数组（自动生成文件名）
     * @param bytes 字节数组
     * @param fileName 原始文件名（用于提取扩展名）
     * @param contentType 内容类型
     * @return 文件在S3中的key
     */
    public String uploadBytes(byte[] bytes, String fileName, String contentType) {
        String objectKey = generateFileName(fileName);
        return uploadBytesToKey(bytes, objectKey, contentType);
    }

    /**
     * 上传字节数组到指定key（不重新生成文件名）
     * @param bytes 字节数组
     * @param key S3存储路径
     * @param contentType 内容类型
     * @return 文件在S3中的key（返回传入的key）
     */
    public String uploadBytesToKey(byte[] bytes, String key, String contentType) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .contentLength((long) bytes.length)
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(bytes));
        log.info("字节数组上传成功: {}", key);
        return key;  // 返回传入的key
    }

    /**
     * 下载文件
     * @param objectKey 对象key
     * @return 文件输入流
     */
    public ResponseInputStream<GetObjectResponse> downloadFile(String objectKey) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            return s3Client.getObject(request);

        } catch (NoSuchKeyException e) {
            log.error("文件不存在: {}，无法下载", objectKey);
            throw new RuntimeException("文件不存在", e);
        } catch (S3Exception e) {
            log.error("下载文件失败: {}", objectKey, e);
            throw new RuntimeException("下载文件失败", e);
        }
    }

    /**
     * 删除单个文件
     * @param objectKey 对象key
     * @return 是否删除成功
     */
    public boolean deleteFile(String objectKey) {
        try {
            DeleteObjectRequest request = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            s3Client.deleteObject(request);
            log.info("文件删除成功: {}", objectKey);
            return true;

        } catch (S3Exception e) {
            log.error("文件删除失败: {}", objectKey, e);
            return false;
        }
    }

    /**
     * 批量删除文件
     * @param objectKeys 对象key列表
     * @return 删除成功的key列表
     */
    public List<String> deleteFiles(List<String> objectKeys) {
        List<ObjectIdentifier> objectsToDelete = objectKeys.stream()
                .map(key -> ObjectIdentifier.builder().key(key).build())
                .collect(Collectors.toList());

        DeleteObjectsRequest request = DeleteObjectsRequest.builder()
                .bucket(bucketName)
                .delete(Delete.builder().objects(objectsToDelete).build())
                .build();

        try {
            DeleteObjectsResponse response = s3Client.deleteObjects(request);
            List<String> deletedKeys = response.deleted().stream()
                    .map(DeletedObject::key)
                    .collect(Collectors.toList());
            log.info("批量删除成功: {}", deletedKeys);
            return deletedKeys;

        } catch (S3Exception e) {
            log.error("批量删除失败", e);
            return List.of();
        }
    }

    /**
     * 检查文件是否存在
     * @param objectKey 对象key
     * @return 是否存在
     */
    public boolean fileExists(String objectKey) {
        try {
            HeadObjectRequest request = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            s3Client.headObject(request);
            return true;

        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            log.error("检查文件存在性失败: {}", objectKey, e);
            return false;
        }
    }

    /**
     * 获取文件元数据
     * @param objectKey 对象key
     * @return 文件元数据
     */
    public HeadObjectResponse getFileMetadata(String objectKey) {
        try {
            HeadObjectRequest request = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            return s3Client.headObject(request);

        } catch (NoSuchKeyException e) {
            log.error("文件不存在: {}，无法获取元数据", objectKey);
            return null;
        } catch (S3Exception e) {
            log.error("获取文件元数据失败: {}", objectKey, e);
            return null;
        }
    }

    /**
     * 复制文件
     * @param sourceKey 源文件key
     * @param destinationKey 目标文件key
     * @return 是否复制成功
     */
    public boolean copyFile(String sourceKey, String destinationKey) {
        try {
            CopyObjectRequest request = CopyObjectRequest.builder()
                    .sourceBucket(bucketName)
                    .sourceKey(sourceKey)
                    .destinationBucket(bucketName)
                    .destinationKey(destinationKey)
                    .build();

            s3Client.copyObject(request);
            log.info("文件复制成功: {} -> {}", sourceKey, destinationKey);
            return true;

        } catch (S3Exception e) {
            log.error("文件复制失败: {} -> {}( {} )", sourceKey, destinationKey, e.getMessage());
            return false;
        }
    }

    /**
     * 生成预签名URL（GET，用于下载）
     * @param objectKey 对象key
     * @param expiryTime 过期时间
     * @param timeUnit 时间单位
     * @return 预签名URL
     */
     public String generatePresignedUrl(String objectKey, int expiryTime, TimeUnit timeUnit) {
         if (objectKey == null || objectKey.isEmpty()) {
             log.warn("对象Key为空，无法生成预签名URL");
             return null;
         }

         if (isPublicDir(objectKey)) {
             return String.format("%s/%s/%s",
                     s3Properties.getEndpoint(),
                     s3Properties.getBucket(),
                     objectKey
             );
         }

         try {
             String contentType = ContentTypeUtils.getContentType(objectKey);
             boolean isPreview = ContentTypeUtils.isPreviewable(objectKey);
             GetObjectRequest.Builder builder = GetObjectRequest.builder()
                     .bucket(bucketName)
                     .key(objectKey);

             if (isPreview) {
                 builder.responseContentDisposition("inline")
                         .responseContentType(contentType);
             } else {
                 builder.responseContentDisposition("attachment");
             }
             GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                     .signatureDuration(Duration.ofMillis(timeUnit.toMillis(expiryTime)))
                     .getObjectRequest(builder.build())
                     .build();
             PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);

             String url = presignedRequest.url().toString();

             log.debug("生成预签名URL成功: {}", url);
             return url;
         } catch (S3Exception e) {
             log.error("生成预签名URL失败: {}", objectKey, e);
             return null;
         }
     }

    /**
     * 生成预签名URL（GET，默认1小时）
     * @param objectKey 对象key
     * @return 预签名URL
     */
    public String generatePresignedUrl(String objectKey) {
        return generatePresignedUrl(objectKey, 1, TimeUnit.HOURS);
    }

    /**
     * 生成预签名URL（GET，指定小时数）
     * @param objectKey 对象key
     * @param expiryHours 过期小时数
     * @return 预签名URL
     */
    public String generatePresignedUrl(String objectKey, int expiryHours) {
        return generatePresignedUrl(objectKey, expiryHours, TimeUnit.HOURS);
    }

    /**
     * 生成上传预签名URL（PUT，用于前端直传）
     * @param objectKey 对象key
     * @param expiryTime 过期时间
     * @param timeUnit 时间单位
     * @return 预签名URL
     */
    public String generatePresignedUploadUrl(String objectKey, int expiryTime, TimeUnit timeUnit) {
        if (objectKey == null || objectKey.isEmpty()) {
            log.warn("对象Key为空，无法生成上传预签名URL");
            return null;
        }

        try {
            String contentType = ContentTypeUtils.getContentType(objectKey);
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(contentType)
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMillis(timeUnit.toMillis(expiryTime)))
                    .putObjectRequest(putObjectRequest)
                    .build();

            PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);
            String url = presignedRequest.url().toString();

            log.debug("生成上传预签名URL成功: {}", url);
            return url;

        } catch (S3Exception e) {
            log.error("生成上传预签名URL失败: {}", objectKey, e);
            return null;
        }
    }

    /**
     * 生成唯一文件名
     * @param originalFilename 原始文件名
     * @return 唯一文件名
     */
    private String generateFileName(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID() + extension;
    }

    /**
     * 读取文件内容为字符串（用于小文件如歌词）
     * @param objectKey 对象key
     * @return 文件内容字符串
     */
    public String readFileContent(String objectKey) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();
            ResponseInputStream<GetObjectResponse> response = s3Client.getObject(request);
            return new String(response.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("读取文件内容失败: {}", objectKey, e);
            throw new RuntimeException("读取文件内容失败", e);
        }
    }

    /**
     * 列出指定前缀下的所有对象
     */
    public List<S3Object> listObjects(String prefix) {
        try {
            ListObjectsV2Request request = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix(prefix)
                    .build();
            ListObjectsV2Response response = s3Client.listObjectsV2(request);
            return response.contents();
        } catch (S3Exception e) {
            log.error("列出对象失败: prefix={}", prefix, e);
            return List.of();
        }
    }

    private boolean isPublicDir(String objectKey) {
        if (objectKey == null || objectKey.isEmpty()) return false;
        return s3Properties.getPublicDirs().stream()
                .anyMatch(objectKey::startsWith);
    }
}
