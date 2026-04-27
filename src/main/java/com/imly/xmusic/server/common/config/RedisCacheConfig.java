package com.imly.xmusic.server.common.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.imly.xmusic.server.vo.SongLyricVO;
import com.imly.xmusic.server.vo.SongVO;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    /**
     * 1️。通用 ObjectMapper（所有缓存共用）
     */
    @Bean
    public ObjectMapper redisObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 支持 LocalDateTime 等
        mapper.registerModule(new JavaTimeModule());

        // 时间不转 timestamp
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 忽略未知字段（防升级炸）
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        return mapper;
    }

    /**
     * 2️。CacheManager（核心）
     */
    @Bean
    @Primary
    public RedisCacheManager cacheManager(RedisConnectionFactory factory,
                                          ObjectMapper redisObjectMapper) {

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig(redisObjectMapper))
                .withInitialCacheConfigurations(cacheConfigs(redisObjectMapper))
                .build();
    }

    /**
     * 3️。默认配置（兜底 cache）
     */
    private RedisCacheConfiguration defaultConfig(ObjectMapper mapper) {

        Jackson2JsonRedisSerializer<Object> serializer =
                new Jackson2JsonRedisSerializer<>(mapper, Object.class);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    }

    /**
     * 4️。按 cacheName 定义不同类型（关键）
     */
    private Map<String, RedisCacheConfiguration> cacheConfigs(ObjectMapper mapper) {

        Map<String, RedisCacheConfiguration> configs = new HashMap<>();

        // 🎵 歌词缓存
        configs.put("lyric",
                buildConfig(mapper, SongLyricVO.class, Duration.ofMinutes(30)));


        // 🎶 歌曲缓存（示例）
        configs.put("song",
                buildConfig(mapper, SongVO.class, Duration.ofMinutes(20)));

        return configs;
    }

    /**
     *  5️。构建具体 cache 配置
     */
    private RedisCacheConfiguration buildConfig(ObjectMapper mapper,
                                                Class<?> type,
                                                Duration ttl) {

        Jackson2JsonRedisSerializer<?> serializer =
                new Jackson2JsonRedisSerializer<>(mapper, type);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    }
}