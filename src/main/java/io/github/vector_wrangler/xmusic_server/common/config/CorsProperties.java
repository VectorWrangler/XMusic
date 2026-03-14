package io.github.vector_wrangler.xmusic_server.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CORS配置属性绑定类
 * 自动绑定配置文件中前缀为 "cors" 的配置项
 */
@Data
@Component
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {
    // 对应配置文件中的 cors.allowed-origin-patterns
    private List<String> allowedOriginPatterns;
    // 对应配置文件中的 cors.allowed-methods
    private List<String> allowedMethods;
    // 对应配置文件中的 cors.allowed-headers
    private List<String> allowedHeaders;
    // 对应配置文件中的 cors.allow-credentials
    private boolean allowCredentials;
    // 对应配置文件中的 cors.max-age
    private Long maxAge = 3600L; // 默认值
}