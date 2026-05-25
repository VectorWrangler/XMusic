package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.common.enums.ImageSize;
import com.imly.xmusic.server.common.enums.Watermark;
import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.service.ImageService;
import com.imly.xmusic.server.service.WatermarkService;
import com.imly.xmusic.server.vo.ImageSizeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private final S3Util s3Util;

    @Lazy
    @Autowired
    private ImageService self;

    private static final double QUALITY = 0.85;
    private static final String FORMAT = "webp";
    @Autowired
    private WatermarkService watermarkService;

    @Override
    public ImageSizeVO getImageSizes(String originalKey) {
        if (originalKey == null || originalKey.isEmpty()) {
            return ImageSizeVO.empty();
        }

        ImageSizeVO sizeVO = new ImageSizeVO();

        sizeVO.setS(self.getImageUrlWithCache(originalKey, ImageSize.S));
        sizeVO.setM(self.getImageUrlWithCache(originalKey, ImageSize.M));
        sizeVO.setL(self.getImageUrlWithCache(originalKey, ImageSize.L));
        sizeVO.setXl(self.getImageUrlWithCache(originalKey, ImageSize.XL));

        return sizeVO;
    }

    @Override
    public String getImageUrl(String originalKey, ImageSize sizeType) {
        if (originalKey == null || originalKey.isEmpty()) {
            return "";
        }

        String sizeKey = generateSizeKey(originalKey, sizeType);

        if (s3Util.fileExists(sizeKey)) {
            return s3Util.generatePresignedUrl(sizeKey);
        }

        // 异步生成缺失的尺寸
        self.generateSize(originalKey, sizeType);

        // 返回原图作为fallback
        return s3Util.generatePresignedUrl(originalKey);
    }

    @Override
    @Cacheable(value = "imageUrl", key = "#originalKey + '_' + #sizeType.code", unless = "#result == null || #result.isEmpty()")
    public String getImageUrlWithCache(String originalKey, ImageSize sizeType) {
        log.info(">>> 缓存未命中，获取图片URL: key={}, size={}", originalKey, sizeType.getCode());
        return getImageUrl(originalKey, sizeType);
    }


    @Override
    @Async("imageAsyncExecutor")
    public void generateAllSizes(String originalKey) {
        log.info("开始生成所有尺寸图片: originalKey={}", originalKey);
        Map<String, String> result = new ConcurrentHashMap<>();

        try {
            // 下载原图
            byte[] originalBytes = downloadBytes(originalKey);
            if (originalBytes == null) {
                log.error("下载原图失败: {}", originalKey);
                CompletableFuture.completedFuture(result);
                return;
            }

            // 生成各尺寸
            Arrays.asList(ImageSize.values()).parallelStream()
                    .forEach(sizeType -> {
                        String url = generateAndUpload(originalBytes, originalKey, sizeType);
                        if (url != null) {
                            result.put(sizeType.getCode(), url);
                        }
                    });

            log.info("所有尺寸图片生成完成: originalKey={}, sizes={}", originalKey, result.size());
        } catch (Exception e) {
            log.error("生成多尺寸图片失败: originalKey={}", originalKey, e);
        }

        CompletableFuture.completedFuture(result);
    }

    @Override
    @Async("imageAsyncExecutor")
    public void generateSize(String originalKey, ImageSize sizeType) {
        log.info("开始生成尺寸图片: originalKey={}, size={}", originalKey, sizeType.getCode());
        // 调用带 @CachePut 的方法，会自动更新缓存
        self.generateAndCacheImageUrl(originalKey, sizeType);
    }

    @Override
    public void deleteImageSizes(String originalKey) {
        if (originalKey == null || originalKey.isEmpty()) {
            return;
        }

        log.info("删除图片所有尺寸: originalKey={}", originalKey);

        for (ImageSize sizeType : ImageSize.values()) {
            String sizeKey = generateSizeKey(originalKey, sizeType);
            s3Util.deleteFile(sizeKey);
        }
    }

    @Override
    public boolean sizeExists(String originalKey, ImageSize sizeType) {
        String sizeKey = generateSizeKey(originalKey, sizeType);
        return s3Util.fileExists(sizeKey);
    }

    @Override
    public void warmupImage(String originalKey) {
        self.generateAllSizes(originalKey);
    }

    /**
     * 生成尺寸图片并更新缓存
     */
    @Override
    @CachePut(value = "imageUrl", key = "#originalKey + '_' + #sizeType.code")
    public String generateAndCacheImageUrl(String originalKey, ImageSize sizeType) {
        log.info("生成图片并更新缓存: key={}, size={}", originalKey, sizeType.getCode());

        try {
            byte[] originalBytes = downloadBytes(originalKey);
            if (originalBytes == null) {
                return s3Util.generatePresignedUrl(originalKey);
            }

            String url = generateAndUpload(originalBytes, originalKey, sizeType);
            return url != null ? url : s3Util.generatePresignedUrl(originalKey);
        } catch (Exception e) {
            log.error("生成图片失败: originalKey={}, size={}", originalKey, sizeType.getCode(), e);
            return s3Util.generatePresignedUrl(originalKey);
        }
    }

    @Override
    @Async("imageAsyncExecutor")
    public void generateWatermarkedImage(String sourceKey, String targetKey, Watermark watermark) {
        log.info("开始生成带水印图片: sourceKey={}, targetKey={}, watermark={}", sourceKey, targetKey, watermark);

        try {
            // 先删除旧的缩略图
            deleteImageSizes(targetKey);

            byte[] originalBytes = downloadBytes(sourceKey);
            if (originalBytes == null) {
                log.error("下载源图片失败: {}", sourceKey);
                return;
            }

            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(originalBytes));
            if (originalImage == null) {
                log.error("读取图片失败: {}", sourceKey);
                return;
            }

            int width = originalImage.getWidth();
            int height = originalImage.getHeight();

            byte[] watermarkedBytes = watermarkService.addWatermark(
                    originalBytes, width, height, FORMAT, watermark);

            s3Util.uploadBytesToKey(watermarkedBytes, targetKey, "image/" + FORMAT);

            // 触发生成各尺寸缩略图
            self.warmupImage(targetKey);

            log.info("带水印图片生成完成: targetKey={}", targetKey);
        } catch (Exception e) {
            log.error("生成带水印图片失败: sourceKey={}, targetKey={}", sourceKey, targetKey, e);
        }
    }

    @Override
    @Async("imageAsyncExecutor")
    public void copyImage(String sourceKey, String targetKey) {
        log.info("开始复制图片: sourceKey={}, targetKey={}", sourceKey, targetKey);

        try {
            // 先删除旧的缩略图
            deleteImageSizes(targetKey);

            byte[] originalBytes = downloadBytes(sourceKey);
            if (originalBytes != null) {
                s3Util.uploadBytesToKey(originalBytes, targetKey, "image/" + FORMAT);
                self.warmupImage(targetKey);
                log.info("图片复制完成: targetKey={}", targetKey);
            }
        } catch (Exception e) {
            log.error("复制图片失败: sourceKey={}, targetKey={}", sourceKey, targetKey, e);
        }
    }

    /**
     * 下载原图字节数组
     */
    private byte[] downloadBytes(String originalKey) {
        try (InputStream inputStream = s3Util.downloadFile(originalKey)) {
            return inputStream.readAllBytes();
        } catch (IOException e) {
            log.error("下载原图失败: {}", originalKey, e);
            return null;
        }
    }

    /**
     * 生成并上传图片
     */
    private String generateAndUpload(byte[] originalBytes, String originalKey, ImageSize sizeType) {
        try {
            String sizeKey = generateSizeKey(originalKey, sizeType);

            log.info("生成的 sizeKey: {}", sizeKey);

            if (s3Util.fileExists(sizeKey)) {
                return s3Util.generatePresignedUrl(sizeKey);
            }

            byte[] finalBytes;

            // 如果是原始尺寸，不需要缩放
            if (sizeType == ImageSize.ORIGINAL) {
                finalBytes = originalBytes;
            } else {
                finalBytes = resizeImage(originalBytes, sizeType);
            }

            String uploadedKey = s3Util.uploadBytesToKey(finalBytes, sizeKey, "image/" + FORMAT);
            return s3Util.generatePresignedUrl(uploadedKey);
        } catch (Exception e) {
            log.error("生成并上传图片失败: originalKey={}, size={}", originalKey, sizeType.getCode(), e);
            return null;
        }
    }

    /**
     * 图片缩放（输出 WebP 格式）
     */
    private byte[] resizeImage(byte[] originalBytes, ImageSize sizeType) throws IOException {
        // 如果是原始尺寸，直接返回原图
        if (sizeType == ImageSize.ORIGINAL) {
            return originalBytes;
        }

        int targetSize = sizeType.getSize();
        if (targetSize <= 0) {
            throw new IllegalArgumentException("Invalid target size: " + targetSize);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(new ByteArrayInputStream(originalBytes))
                .size(targetSize, targetSize)
                .outputFormat(FORMAT)
                .outputQuality(QUALITY)
                .keepAspectRatio(true)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    /**
     * 生成尺寸图片的S3 Key（扩展名改为 .webp）
     * 例如: covers/album/123.jpg -> covers/album/s/123.webp
     */
    private String generateSizeKey(String originalKey, ImageSize sizeType) {
        int lastSlash = originalKey.lastIndexOf('/');
        int lastDot = originalKey.lastIndexOf('.');

        // 获取文件名（不含扩展名）
        String baseName;
        if (lastDot == -1) {
            baseName = originalKey;
        } else {
            baseName = originalKey.substring(0, lastDot);
        }

        if (lastSlash == -1) {
            // 没有目录，直接放在尺寸目录下
            return sizeType.getCode() + "/" + baseName + "." + FORMAT;
        }

        // 有目录结构
        String directory = originalKey.substring(0, lastSlash);
        String fileName = originalKey.substring(lastSlash + 1);
        String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.') == -1 ? fileName.length() : fileName.lastIndexOf('.'));

        // 在原目录下创建尺寸子目录，扩展名统一为 .webp
        return directory + "/" + sizeType.getCode() + "/" + nameWithoutExt + "." + FORMAT;
    }
}