package com.imly.xmusic.server.service.impl;

import com.imly.xmusic.server.common.enums.Watermark;
import com.imly.xmusic.server.service.WatermarkService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 水印服务实现类
 */
@Slf4j
@Service
public class WatermarkServiceImpl implements WatermarkService {

    // 缓存已加载的水印图片
    private final Map<Watermark, BufferedImage> watermarkCache = new ConcurrentHashMap<>();

    // 水印功能总开关
    private boolean watermarkEnabled = true;

    /**
     * 初始化：加载所有水印图片
     */
    @PostConstruct
    public void init() {
        for (Watermark watermark : Watermark.values()) {
            loadWatermark(watermark);
        }
    }

    /**
     * 加载指定类型的水印
     */
    private void loadWatermark(Watermark watermark) {
        try {
            String path = "watermarks/" + watermark.fileName;
            ClassPathResource resource = new ClassPathResource(path);

            if (!resource.exists()) {
                log.warn("水印图片不存在: {}", path);
                return;
            }

            try (InputStream inputStream = resource.getInputStream()) {
                BufferedImage image = ImageIO.read(inputStream);
                if (image != null) {
                    watermarkCache.put(watermark, image);
                    log.info("水印加载成功: {} ({}x{})", watermark.name(), image.getWidth(), image.getHeight());
                } else {
                    log.error("水印图片读取失败: {}", path);
                }
            }
        } catch (IOException e) {
            log.error("水印加载失败: {}", watermark.name(), e);
        }
    }

    @Override
    public byte[] addWatermark(byte[] imageBytes, int width, int height, String format, Watermark watermark) throws IOException {
        if (!watermarkEnabled) {
            return imageBytes;
        }

        BufferedImage watermarkImage = watermarkCache.get(watermark);
        if (watermarkImage == null) {
            log.debug("水印未加载: {}", watermark.name());
            return imageBytes;
        }

        // 使用水印原始尺寸（不缩放）
        int watermarkWidth = watermarkImage.getWidth();
        int watermarkHeight = watermarkImage.getHeight();

        // 如果水印图片大于目标图片，才进行缩放（避免溢出）
        BufferedImage finalWatermark = watermarkImage;
        int finalWidth = watermarkWidth;
        int finalHeight = watermarkHeight;

        if (watermarkWidth > width || watermarkHeight > height) {
            // 水印太大，按比例缩放到适应目标图片
            double scale = Math.min((double) width / watermarkWidth, (double) height / watermarkHeight);
            finalWidth = (int) (watermarkWidth * scale);
            finalHeight = (int) (watermarkHeight * scale);
            finalWatermark = Thumbnails.of(watermarkImage)
                    .size(finalWidth, finalHeight)
                    .keepAspectRatio(true)
                    .asBufferedImage();
            log.debug("水印过大，已缩放至适应图片: {}x{} -> {}x{}", watermarkWidth, watermarkHeight, finalWidth, finalHeight);
        }

        // 添加水印（使用原始或缩放后的水印）
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Thumbnails.of(new ByteArrayInputStream(imageBytes))
                .size(width, height)
                .watermark(watermark.position, finalWatermark, watermark.opacity)
                .outputFormat(format)
                .toOutputStream(outputStream);

        log.debug("水印添加成功: type={}, 水印原始尺寸={}x{}, 实际使用尺寸={}x{}, position={}",
                watermark.name(), watermarkWidth, watermarkHeight, finalWidth, finalHeight, watermark.position);

        return outputStream.toByteArray();
    }

    @Override
    public byte[] addWatermark(byte[] imageBytes, String format, Watermark watermark) throws IOException {
        if (!watermarkEnabled) {
            return imageBytes;
        }

        // 读取图片获取尺寸
        BufferedImage tempImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (tempImage == null) {
            log.warn("无法读取图片尺寸，跳过添加水印");
            return imageBytes;
        }

        return addWatermark(imageBytes, tempImage.getWidth(), tempImage.getHeight(), format, watermark);
    }

    @Override
    public byte[] addWatermarks(byte[] imageBytes, int width, int height, String format, Watermark... watermarks) throws IOException {
        byte[] result = imageBytes;
        for (Watermark watermark : watermarks) {
            result = addWatermark(result, width, height, format, watermark);
        }
        return result;
    }

    @Override
    public boolean shouldAddWatermark(String originalKey, Watermark watermark) {
        if (!watermarkEnabled) {
            return false;
        }

        if (!watermarkCache.containsKey(watermark)) {
            return false;
        }

//        // 根据不同水印类型判断业务场景
//        return switch (watermark) {
//            case HEART ->
//                // 只有歌单封面添加爱心水印
//                    originalKey != null && originalKey.contains("playlists/");
//            default -> false;
//        };
        return false;
    }

    @Override
    public boolean isAvailable(Watermark watermark) {
        return watermarkCache.containsKey(watermark);
    }

    @Override
    public void reloadWatermark(Watermark watermark) {
        log.info("重新加载水印: {}", watermark.name());
        watermarkCache.remove(watermark);
        loadWatermark(watermark);
    }

    @Override
    public void setWatermarkEnabled(boolean enabled) {
        this.watermarkEnabled = enabled;
        log.info("水印功能已{}", enabled ? "启用" : "禁用");
    }

    @Override
    public Map<String, String> getLoadedWatermarks() {
        Map<String, String> result = new ConcurrentHashMap<>();
        for (Map.Entry<Watermark, BufferedImage> entry : watermarkCache.entrySet()) {
            BufferedImage img = entry.getValue();
            result.put(entry.getKey().name(), img.getWidth() + "x" + img.getHeight());
        }
        return result;
    }
}