package com.imly.xmusic.server.service;

import com.imly.xmusic.server.common.enums.Watermark;

import java.io.IOException;
import java.util.Map;

/**
 * 水印服务接口
 */
public interface WatermarkService {

    /**
     * 为图片添加水印
     *
     * @param imageBytes 原始图片字节数组
     * @param width      目标图片宽度
     * @param height     目标图片高度
     * @param format     输出格式（jpg/png/webp）
     * @param watermark  水印类型
     * @return 带水印的图片字节数组
     */
    byte[] addWatermark(byte[] imageBytes, int width, int height, String format, Watermark watermark) throws IOException;

    /**
     * 为图片添加水印（自动获取图片尺寸）
     *
     * @param imageBytes 原始图片字节数组
     * @param format     输出格式
     * @param watermark  水印类型
     * @return 带水印的图片字节数组
     */
    byte[] addWatermark(byte[] imageBytes, String format, Watermark watermark) throws IOException;

    /**
     * 添加多个水印（按顺序添加）
     *
     * @param imageBytes 原始图片字节数组
     * @param width      目标图片宽度
     * @param height     目标图片高度
     * @param format     输出格式
     * @param watermarks 水印类型列表
     * @return 带水印的图片字节数组
     */
    byte[] addWatermarks(byte[] imageBytes, int width, int height, String format, Watermark... watermarks) throws IOException;

    /**
     * 判断是否应该添加水印
     *
     * @param originalKey 原始图片Key
     * @param watermark   水印类型
     * @return 是否应该添加
     */
    boolean shouldAddWatermark(String originalKey, Watermark watermark);

    /**
     * 检查水印是否已加载
     *
     * @param watermark 水印类型
     * @return 是否可用
     */
    boolean isAvailable(Watermark watermark);

    /**
     * 重新加载水印
     *
     * @param watermark 水印类型
     */
    void reloadWatermark(Watermark watermark);

    /**
     * 启用/禁用水印功能
     *
     * @param enabled 是否启用
     */
    void setWatermarkEnabled(boolean enabled);

    /**
     * 获取所有已加载的水印信息
     *
     * @return 水印名称 -> 尺寸信息
     */
    Map<String, String> getLoadedWatermarks();
}
