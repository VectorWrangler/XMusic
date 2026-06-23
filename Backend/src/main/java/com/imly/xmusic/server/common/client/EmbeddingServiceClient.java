package com.imly.xmusic.server.common.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import org.springframework.core.ParameterizedTypeReference;

import java.util.Map;

/**
 * 调用 Python Embedding 微服务的 HTTP 客户端。
 * <p>
 * 所有调用均为异步 fire-and-forget，不阻塞主请求线程。
 * </p>
 */
@Slf4j
@Service
public class EmbeddingServiceClient {

    private final RestClient restClient;

    public EmbeddingServiceClient(
            @Value("${embedding-service.base-url:http://localhost:8000}") String baseUrl
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        log.info("EmbeddingServiceClient initialized: baseUrl={}", baseUrl);
    }

    /**
     * 异步触发向量生成（fire-and-forget）。
     * 不等待结果，不阻塞调用方。
     *
     * @param songId 歌曲 ID
     */
    @Async("commonAsyncExecutor")
    public void triggerEmbeddingGeneration(Long songId) {
        try {
            Map<String, Object> response = restClient.post()
                    .uri("/api/embedding/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("song_id", songId))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() { });

            if (response != null) {
                log.info("Embedding generation triggered: songId={}, status={}, message={}",
                        songId, response.get("status"), response.get("message"));
            }
        } catch (Exception e) {
            log.warn("Failed to trigger embedding generation for songId={}: {}", songId, e.getMessage());
        }
    }
}
