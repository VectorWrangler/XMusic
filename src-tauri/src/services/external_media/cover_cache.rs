use std::collections::HashMap;
use std::io::Cursor;
use std::sync::{LazyLock, Mutex};

use log::{debug, error, info};

/// 封面数据缓存（URL → 原始字节）
static COVER_CACHE: LazyLock<Mutex<HashMap<String, Vec<u8>>>> =
    LazyLock::new(|| Mutex::new(HashMap::new()));
static LAST_COVER_URL: LazyLock<Mutex<Option<String>>> =
    LazyLock::new(|| Mutex::new(None));

/// 获取封面字节：从缓存取，缓存未命中时从 URL 下载
pub(crate) async fn get_cover_bytes(url: Option<&str>) -> Option<Vec<u8>> {
    let url = url?;

    // 先查缓存
    {
        let cache = COVER_CACHE.lock().ok()?;
        if let Some(bytes) = cache.get(url) {
            debug!("封面缓存命中: {}", url);
            return Some(bytes.clone());
        }
    }

    // 下载
    info!("下载封面: {}", url);
    let raw_bytes = match reqwest::get(url).await {
        Ok(response) => response.bytes().await.ok()?.to_vec(),
        Err(e) => {
            error!("封面下载失败: {}: {:?}", url, e);
            return None;
        }
    };
    debug!("封面下载完成: {} 字节", raw_bytes.len());

    // 统一转为 JPEG（系统媒体控件不支持 WebP 等格式）
    let jpeg_bytes = match image::load_from_memory(&raw_bytes) {
        Ok(img) => {
            let mut buf = Vec::new();
            if img.write_to(&mut Cursor::new(&mut buf), image::ImageFormat::Jpeg).is_ok() {
                debug!("封面已转为 JPEG: {} 字节", buf.len());
                buf
            } else {
                // 转码失败，用原始字节
                debug!("封面转 JPEG 失败，使用原始格式");
                raw_bytes
            }
        }
        Err(e) => {
            debug!("封面解码失败 ({:?})，使用原始格式", e);
            raw_bytes
        }
    };

    // 写入缓存
    if let Ok(mut cache) = COVER_CACHE.lock() {
        cache.insert(url.to_string(), jpeg_bytes.clone());
        // 限制缓存大小，避免内存泄漏
        if cache.len() > 10 {
            cache.clear();
            cache.insert(url.to_string(), jpeg_bytes.clone());
        }
    }

    Some(jpeg_bytes)
}

/// 检查封面 URL 是否变更
pub(crate) fn is_cover_url_changed(url: Option<&str>) -> bool {
    match url {
        Some(url) => {
            let mut last = LAST_COVER_URL.lock().unwrap();
            if last.as_deref() == Some(url) {
                false
            } else {
                *last = Some(url.to_string());
                true
            }
        }
        None => false,
    }
}
