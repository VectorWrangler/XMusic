package io.github.vector_wrangler.xmusic_server.common.util;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class NicknameGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    // 从配置文件读取列表
    @Value("${app.nickname.adjectives:}")
    private String[] adjectivesConfig;

    @Value("${app.nickname.nouns:}")
    private String[] nounsConfig;

    @Value("${app.nickname.emojis:}")
    private String[] emojisConfig;

    // 存储解析后的列表
    private List<String> adjectives;
    private List<String> nouns;
    private List<String> emojis;

    // 默认词库（当配置为空时使用）
    private static final List<String> DEFAULT_ADJECTIVES = Arrays.asList(
            "节奏", "旋律", "音符", "摇滚", "爵士", "古典", "流行", "民谣"
    );

    private static final List<String> DEFAULT_NOUNS = Arrays.asList(
            "歌者", "乐手", "听众", "粉丝", "制作人", "吉他手", "鼓手", "音乐家"
    );

    private static final List<String> DEFAULT_EMOJIS = Arrays.asList(
            "🎵", "🎶", "🎸", "🎹", "🥁", "🎤", "🎧", "❤️"
    );

    @PostConstruct
    public void init() {
        // 解析配置的形容词
        this.adjectives = parseConfigArray(adjectivesConfig);
        if (this.adjectives.isEmpty()) {
            this.adjectives = DEFAULT_ADJECTIVES;
        }

        // 解析配置的名词
        this.nouns = parseConfigArray(nounsConfig);
        if (this.nouns.isEmpty()) {
            this.nouns = DEFAULT_NOUNS;
        }

        // 解析配置的emoji
        this.emojis = parseConfigArray(emojisConfig);
        if (this.emojis.isEmpty()) {
            this.emojis = DEFAULT_EMOJIS;
        }
    }

    /**
     * 解析配置数组，处理可能的分隔符
     */
    private List<String> parseConfigArray(String[] config) {
        if (config == null || config.length == 0) {
            return new ArrayList<>();
        }

        // 如果只有一个元素且包含逗号，按逗号分割
        if (config.length == 1 && config[0].contains(",")) {
            return Arrays.stream(config[0].split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }

        // 直接使用数组
        return Arrays.stream(config)
                .filter(s -> s != null && !s.trim().isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * 生成随机昵称：形容词 + 名词 + 可选的Emoji
     */
    public String generate() {
        StringBuilder sb = new StringBuilder();

        // 随机选一个形容词
        sb.append(adjectives.get(RANDOM.nextInt(adjectives.size())));

        // 随机选一个名词
        sb.append(nouns.get(RANDOM.nextInt(nouns.size())));

        // 50%概率添加Emoji
        if (RANDOM.nextBoolean() && !emojis.isEmpty()) {
            sb.append(emojis.get(RANDOM.nextInt(emojis.size())));
        }

        return sb.toString();
    }
}