package com.imly.xmusic.server.service.impl

import com.imly.xmusic.server.common.enums.Watermark
import com.imly.xmusic.server.service.WatermarkService
import jakarta.annotation.PostConstruct
import net.coobird.thumbnailator.Thumbnails
import org.slf4j.LoggerFactory
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.imageio.ImageIO
import kotlin.math.min

@Service
class WatermarkServiceImpl : WatermarkService {

    private val watermarkCache = mutableMapOf<Watermark, BufferedImage>()

    @Volatile
    private var watermarkEnabled = true

    @PostConstruct
    fun init() {
        Watermark.entries.forEach { loadWatermark(it) }
    }

    private fun loadWatermark(watermark: Watermark) {
        try {
            val path = "watermarks/${watermark.fileName}"
            val resource = ClassPathResource(path)

            if (!resource.exists()) {
                log.warn("水印图片不存在: {}", path)
                return
            }

            resource.inputStream.use { stream ->
                val image = ImageIO.read(stream)
                if (image != null) {
                    watermarkCache[watermark] = image
                    log.info("水印加载成功: {} ({}x{})", watermark.name, image.width, image.height)
                } else {
                    log.error("水印图片读取失败: {}", path)
                }
            }
        } catch (e: IOException) {
            log.error("水印加载失败: {}", watermark.name, e)
        }
    }

    override fun addWatermark(
        imageBytes: ByteArray,
        width: Int,
        height: Int,
        format: String,
        watermark: Watermark
    ): ByteArray {
        if (!watermarkEnabled) return imageBytes

        val watermarkImage = watermarkCache[watermark]
        if (watermarkImage == null) {
            log.debug("水印未加载: {}", watermark.name)
            return imageBytes
        }

        val wmw = watermarkImage.width
        val wmh = watermarkImage.height

        val (finalImage, finalW, finalH) = if (wmw > width || wmh > height) {
            val scale = min(width.toDouble() / wmw, height.toDouble() / wmh)
            val fw = (wmw * scale).toInt()
            val fh = (wmh * scale).toInt()
            log.debug("水印过大，已缩放至适应图片: {}x{} -> {}x{}", wmw, wmh, fw, fh)
            val scaled = Thumbnails.of(watermarkImage)
                .size(fw, fh)
                .keepAspectRatio(true)
                .asBufferedImage()
            Triple(scaled, fw, fh)
        } else {
            Triple(watermarkImage, wmw, wmh)
        }

        val output = ByteArrayOutputStream()
        Thumbnails.of(ByteArrayInputStream(imageBytes))
            .size(width, height)
            .watermark(watermark.position, finalImage, watermark.opacity)
            .outputFormat(format)
            .toOutputStream(output)

        log.debug("水印添加成功: type={}, 水印原始尺寸={}x{}, 实际使用尺寸={}x{}, position={}",
            watermark.name, wmw, wmh, finalW, finalH, watermark.position)

        return output.toByteArray()
    }

    override fun addWatermark(imageBytes: ByteArray, format: String, watermark: Watermark): ByteArray {
        if (!watermarkEnabled) return imageBytes

        val temp = ImageIO.read(ByteArrayInputStream(imageBytes))
        if (temp == null) {
            log.warn("无法读取图片尺寸，跳过添加水印")
            return imageBytes
        }

        return addWatermark(imageBytes, temp.width, temp.height, format, watermark)
    }

    override fun addWatermarks(
        imageBytes: ByteArray,
        width: Int,
        height: Int,
        format: String,
        vararg watermarks: Watermark
    ): ByteArray {
        var result = imageBytes
        for (wm in watermarks) {
            result = addWatermark(result, width, height, format, wm)
        }
        return result
    }

    override fun shouldAddWatermark(originalKey: String, watermark: Watermark): Boolean {
        if (!watermarkEnabled) return false
        return watermark in watermarkCache
    }

    override fun isAvailable(watermark: Watermark): Boolean = watermark in watermarkCache

    override fun reloadWatermark(watermark: Watermark) {
        log.info("重新加载水印: {}", watermark.name)
        watermarkCache.remove(watermark)
        loadWatermark(watermark)
    }

    override fun setWatermarkEnabled(enabled: Boolean) {
        watermarkEnabled = enabled
        log.info("水印功能已{}", if (enabled) "启用" else "禁用")
    }

    override fun getLoadedWatermarks(): Map<String, String> =
        watermarkCache.mapKeys { it.key.name }
            .mapValues { (_, img) -> "${img.width}x${img.height}" }

    companion object {
        private val log = LoggerFactory.getLogger(WatermarkServiceImpl::class.java)
    }
}
