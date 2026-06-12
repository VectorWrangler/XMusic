package com.imly.xmusic.server.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ContentTypeUtils {

    /**
     * 根据文件扩展名获取 Content-Type
     * @param fileName 文件名或文件Key
     * @return Content-Type
     */
    public static String getContentType(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "application/octet-stream";
        }

        String extension = getFileExtension(fileName);

        return switch (extension) {
            // 音频格式
            case "mp3" -> "audio/mpeg";
            case "flac" -> "audio/flac";
            case "wav" -> "audio/wav";
            case "m4a" -> "audio/mp4a-latm";
            case "aac" -> "audio/aac";
            case "ogg" -> "audio/ogg";
            case "wma" -> "audio/x-ms-wma";

            // 图片格式
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            case "bmp" -> "image/bmp";
            case "svg" -> "image/svg+xml";

            // 歌词/文本格式
            case "lrc" -> "text/plain";
            case "txt" -> "text/plain";
            case "json" -> "application/json";
            case "xml" -> "application/xml";

            // 视频格式
            case "mp4" -> "video/mp4";
            case "avi" -> "video/x-msvideo";
            case "mov" -> "video/quicktime";
            case "mkv" -> "video/x-matroska";

            // 默认
            default -> "application/octet-stream";
        };
    }

    /**
     * 获取文件扩展名（小写，不带点）
     */
    private static String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * 判断文件是否可以在浏览器中预览
     */
    public static boolean isPreviewable(String fileName) {
        String extension = getFileExtension(fileName);

        return switch (extension) {
            case "mp3", "flac", "wav", "m4a", "aac", "ogg" -> true;  // 音频
            case "jpg", "jpeg", "png", "gif", "webp" -> true;        // 图片
            case "lrc", "txt" -> true;                                // 文本
            default -> false;
        };
    }

    /**
     * 判断是否是音频文件
     */
    public static boolean isAudio(String fileName) {
        String extension = getFileExtension(fileName);

        return switch (extension) {
            case "mp3", "flac", "wav", "m4a", "aac", "ogg", "wma" -> true;
            default -> false;
        };
    }

    /**
     * 判断是否是图片文件
     */
    public static boolean isImage(String fileName) {
        String extension = getFileExtension(fileName);

        return switch (extension) {
            case "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg" -> true;
            default -> false;
        };
    }
}