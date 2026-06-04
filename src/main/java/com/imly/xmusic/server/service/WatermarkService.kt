package com.imly.xmusic.server.service

import com.imly.xmusic.server.common.enums.Watermark

/**
 * 图片水印服务接口。
 *
 * 支持在图片上叠加水印图片（如爱心图标），用于喜欢歌单封面等场景。
 * 水印图片从 `classpath:watermarks/` 目录加载，启动时缓存至内存。
 */
interface WatermarkService {

    /**
     * 为指定尺寸的图片添加单个水印。
     *
     * 若水印尺寸超过原图会自动等比缩放至适应。水印添加后输出时保持指定宽高。
     *
     * @param imageBytes 原始图片字节数组
     * @param width      输出图片宽度（像素）
     * @param height     输出图片高度（像素）
     * @param format     输出图片格式（如 "webp", "jpg", "png"）
     * @param watermark  水印类型（定义位置、透明度等）
     * @return 添加水印后的图片字节数组；若水印功能禁用或水印未加载则返回原图
     */
    fun addWatermark(imageBytes: ByteArray, width: Int, height: Int, format: String, watermark: Watermark): ByteArray

    /**
     * 为图片添加单个水印（自动从图片数据读取宽高）。
     *
     * 先解析输入图片尺寸，再委托给 [addWatermark] 的五参数版本。
     *
     * @param imageBytes 原始图片字节数组
     * @param format     输出图片格式
     * @param watermark  水印类型
     * @return 添加水印后的图片字节数组；若无法读取图片尺寸或水印功能禁用则返回原图
     */
    fun addWatermark(imageBytes: ByteArray, format: String, watermark: Watermark): ByteArray

    /**
     * 为图片依次叠加多个水印。
     *
     * 按传入顺序逐个调用 [addWatermark]，上一个水印的输出作为下一个的输入。
     *
     * @param imageBytes 原始图片字节数组
     * @param width      输出图片宽度
     * @param height     输出图片高度
     * @param format     输出图片格式
     * @param watermarks 可变参数，要叠加的水印类型列表
     * @return 叠加所有水印后的图片字节数组
     */
    fun addWatermarks(imageBytes: ByteArray, width: Int, height: Int, format: String, vararg watermarks: Watermark): ByteArray

    /**
     * 判断是否应该为指定图片添加水印。
     *
     * 同时检查水印功能开关和水印图片是否已加载。
     *
     * @param originalKey 原始图片的 S3 key（预留，当前仅用于兼容性检查）
     * @param watermark   水印类型
     * @return true 表示需要且可以添加水印
     */
    fun shouldAddWatermark(originalKey: String, watermark: Watermark): Boolean

    /**
     * 判断指定水印图片是否已加载可用。
     *
     * @param watermark 水印类型
     * @return true 表示水印图片已在内存中
     */
    fun isAvailable(watermark: Watermark): Boolean

    /**
     * 重新加载指定水印图片（热更新）。
     *
     * 清除内存缓存并从 classpath 重新读取水印文件。
     *
     * @param watermark 水印类型
     */
    fun reloadWatermark(watermark: Watermark)

    /**
     * 设置水印功能全局开关。
     *
     * 关闭后所有 [addWatermark] 类方法直接返回原图。
     *
     * @param enabled true 启用水印，false 禁用
     */
    fun setWatermarkEnabled(enabled: Boolean)

    /**
     * 获取当前已加载的水印列表及其尺寸信息。
     *
     * @return Map，key 为水印枚举名称，value 为尺寸（如 "128x128"）
     */
    fun getLoadedWatermarks(): Map<String, String>
}
