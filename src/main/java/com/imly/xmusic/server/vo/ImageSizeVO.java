package com.imly.xmusic.server.vo;

import lombok.Data;

/**
 * 多尺寸图片VO
 */
@Data
public class ImageSizeVO {
    private String s;   // 小图 128x128
    private String m;   // 中图 256x256
    private String l;   // 大图 512x512
    private String xl;  // 超大图 1024x1024


    public static ImageSizeVO empty() {
        ImageSizeVO vo = new ImageSizeVO();
        vo.setS("");
        vo.setM("");
        vo.setL("");
        vo.setXl("");
        return vo;
    }

    public String getByCode(String code) {
        return switch (code) {
            case "s" -> s;
            case "m" -> m;
            case "l" -> l;
            case "xl" -> xl;
            default -> l;
        };
    }
}

