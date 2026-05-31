package com.imly.xmusic.server.service

import com.imly.xmusic.server.common.enums.Watermark

interface WatermarkService {

    fun addWatermark(imageBytes: ByteArray, width: Int, height: Int, format: String, watermark: Watermark): ByteArray

    fun addWatermark(imageBytes: ByteArray, format: String, watermark: Watermark): ByteArray

    fun addWatermarks(imageBytes: ByteArray, width: Int, height: Int, format: String, vararg watermarks: Watermark): ByteArray

    fun shouldAddWatermark(originalKey: String, watermark: Watermark): Boolean

    fun isAvailable(watermark: Watermark): Boolean

    fun reloadWatermark(watermark: Watermark)

    fun setWatermarkEnabled(enabled: Boolean)

    fun getLoadedWatermarks(): Map<String, String>
}
