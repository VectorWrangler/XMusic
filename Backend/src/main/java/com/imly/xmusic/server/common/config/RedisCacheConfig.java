package com.imly.xmusic.server.common.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.imly.xmusic.server.common.result.PageResult;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    /**
     * 1. ObjectMapper（Jackson 3 版本）
     */
    @Bean
    public ObjectMapper redisObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 支持 LocalDateTime 等
        mapper.registerModule(new JavaTimeModule());

        // 时间不转 timestamp
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 忽略未知字段
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        return mapper;
    }

    /**
     * 2. 创建类型安全的 PolymorphicTypeValidator
     * 允许所有 Entity/VO 类，拒绝不安全的类型
     */
    private PolymorphicTypeValidator createTypeValidator() {
        return BasicPolymorphicTypeValidator.builder()
                // 允许你的所有 Entity/VO 包
                .allowIfSubType("com.imly.xmusic.server.vo.")
                .allowIfSubType("com.imly.xmusic.server.entity.")
                .allowIfSubType("com.imly.xmusic.server.dto.")

                // 允许分页类型
                .allowIfSubType(PageResult.class)

                // 允许 Java 标准集合类（List, Set, Map 等）
                .allowIfSubType("java.util.")
                .allowIfSubType("java.lang.")
                .allowIfSubType("java.time.")  // LocalDateTime, LocalDate 等

                // 允许数组类型
                .allowIfSubType("[L")

                // 允许 Spring 缓存 NullValue
                .allowIfSubType("org.springframework.cache.support.NullValue")

                // 拒绝不安全的类型（默认行为）
                .build();
    }

    /**
     * 3. 主 CacheManager - 安全版本
     */
    @Bean
    @Primary
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {

        PolymorphicTypeValidator ptv = createTypeValidator();

        GenericJacksonJsonRedisSerializer serializer =
                GenericJacksonJsonRedisSerializer.builder()
                        // 使用安全的默认类型（需要类型验证器）
                        .enableDefaultTyping(ptv)
                        // 启用 NullValue 支持
                        .enableSpringCacheNullValueSupport("@class")
                        // 指定类型属性名（默认为 @class）
                        .typePropertyName("@class")
                        .build();

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs())
                .build();
    }

    /**
     * 4. 按缓存名称配置不同的 TTL
     */
    private Map<String, RedisCacheConfiguration> cacheConfigs() {
        Map<String, RedisCacheConfiguration> configs = new HashMap<>();

        // 歌词缓存 - 30分钟
        configs.put("lyric", buildConfig(Duration.ofMinutes(30)));

        // 歌曲缓存 - 20分钟
        configs.put("song", buildConfig(Duration.ofMinutes(20)));

        // 歌曲艺人缓存 - 1小时
        configs.put("songArtists", buildConfig(Duration.ofHours(1)));

        // 歌单预览歌曲 - 10分钟
        configs.put("playlistPreviewSongs", buildConfig(Duration.ofMinutes(10)));

        // 歌单基本信息 - 2小时（变化少）
        configs.put("playlist", buildConfig(Duration.ofHours(2)));

        // 歌单ID列表- 10分钟
        configs.put("playlistSongIds", buildConfig(Duration.ofMinutes(10)));

        // 歌单详情 - 30分钟（包含预览歌曲和创建者信息）
        configs.put("playlistDetail", buildConfig(Duration.ofMinutes(30)));

        // 用户收藏歌曲列表 - 30分钟
        configs.put("userPlaylist", buildConfig(Duration.ofMinutes(30)));

        // 歌单歌曲列表 - 2小时
        configs.put("playlistSongs", buildConfig(Duration.ofHours(2)));

        // 每日歌曲推荐 - 24小时（每天刷新一次）
        configs.put("dailySongs", buildConfig(Duration.ofHours(24)));

        // 最近播放 - 5分钟（频繁写入，短暂缓存）
        configs.put("recentPlay", buildConfig(Duration.ofMinutes(5)));

        // 用户简单信息 - 10分钟
        configs.put("simpleUserInfo", buildConfig(Duration.ofMinutes(10)));

        // 用户根据标识符查询 - 2小时
        configs.put("userByIdentifier", buildConfig(Duration.ofHours(2)));

        // 用户角色 - 2小时
        configs.put("userRoles", buildConfig(Duration.ofHours(2)));

        // 用户根据ID查询 - 2小时
        configs.put("userById", buildConfig(Duration.ofHours(2)));

        // 歌曲URL - 5分钟（预签名URL有时效性）
        configs.put("songUrl", buildConfig(Duration.ofMinutes(5)));

        // 图片URL缓存 - 24小时（图片URL变化不频繁）
        configs.put("imageUrl", buildConfig(Duration.ofHours(24)));

        return configs;
    }

    /**
     * 5. 构建具体缓存配置
     */
    private RedisCacheConfiguration buildConfig(Duration ttl) {
        PolymorphicTypeValidator ptv = createTypeValidator();

        GenericJacksonJsonRedisSerializer serializer =
                GenericJacksonJsonRedisSerializer.builder()
                        .enableDefaultTyping(ptv)
                        .enableSpringCacheNullValueSupport("@class")
                        .typePropertyName("@class")
                        .build();

        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));

        // 设置 TTL，Duration.ZERO 表示永久缓存
        if (!Duration.ZERO.equals(ttl)) {
            config = config.entryTtl(ttl);
        }

        return config;
    }
}