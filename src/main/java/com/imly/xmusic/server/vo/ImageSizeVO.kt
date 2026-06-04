package com.imly.xmusic.server.vo

/**
 * 多尺寸图片VO
 */
data class ImageSizeVO(
    var s: String = "",
    var m: String = "",
    var l: String = "",
    var xl: String = ""
) {
    fun getByCode(code: String): String = when (code) {
        "s" -> s
        "m" -> m
        "l" -> l
        "xl" -> xl
        else -> l
    }

    companion object {
        @JvmStatic
        fun empty(): ImageSizeVO = ImageSizeVO()
    }
}
