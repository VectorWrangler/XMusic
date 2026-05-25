package com.imly.xmusic.server.service;

import com.imly.xmusic.server.common.enums.ImageSize;
import com.imly.xmusic.server.common.enums.Watermark;
import com.imly.xmusic.server.vo.ImageSizeVO;
import org.springframework.cache.annotation.CachePut;
import org.springframework.scheduling.annotation.Async;

/**
 * 图片多尺寸处理服务接口
 */
public interface ImageService {

    /**
     * 获取图片的所有尺寸URL
     *
     * @param originalKey 原图S3 Key
     * @return 多尺寸图片VO，包含 s/m/l/xl 四种尺寸的URL
     */
    ImageSizeVO getImageSizes(String originalKey);

    /**
     * 获取指定尺寸的图片URL（同步，不存在时触发异步生成）
     *
     * @param originalKey 原图S3 Key
     * @param sizeType 尺寸类型
     * @return 图片URL，如果尺寸图片不存在则返回原图URL并异步生成
     */
    String getImageUrl(String originalKey, ImageSize sizeType);

    /**
     * 获取指定尺寸的图片URL（带缓存）
     *
     * @param originalKey 原图S3 Key
     * @param sizeType 尺寸类型
     * @return 图片URL
     */
    String getImageUrlWithCache(String originalKey, ImageSize sizeType);

    /**
     * 异步生成所有尺寸图片
     *
     * @param originalKey 原图S3 Key
     */
    @Async
    void generateAllSizes(String originalKey);

    /**
     * 异步生成指定尺寸图片
     *
     * @param originalKey 原图S3 Key
     * @param sizeType    尺寸类型
     */
    @Async
    void generateSize(String originalKey, ImageSize sizeType);

    /**
     * 删除图片的所有尺寸版本
     *
     * @param originalKey 原图S3 Key
     */
    void deleteImageSizes(String originalKey);

    /**
     * 检查指定尺寸的图片是否存在
     *
     * @param originalKey 原图S3 Key
     * @param sizeType 尺寸类型
     * @return true-存在，false-不存在
     */
    boolean sizeExists(String originalKey, ImageSize sizeType);

    /**
     * 预热图片（提前生成所有尺寸，用于上传后或热点图片）
     *
     * @param originalKey 原图S3 Key
     */
    void warmupImage(String originalKey);

    /**
     * 生成尺寸图片并更新缓存
     */
    String generateAndCacheImageUrl(String originalKey, ImageSize sizeType);

    /**
     * 生成带水印的图片
     *
     * @param sourceKey 源图片Key
     * @param targetKey 目标图片Key
     * @param watermark 水印类型
     */
    void generateWatermarkedImage(String sourceKey, String targetKey, Watermark watermark);

    /**
     * 复制图片到新位置
     *
     * @param sourceKey 源图片Key
     * @param targetKey 目标图片Key
     */
    void copyImage(String sourceKey, String targetKey);
}