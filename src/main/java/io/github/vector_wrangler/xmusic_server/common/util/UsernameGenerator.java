package io.github.vector_wrangler.xmusic_server.common.util;

import io.github.vector_wrangler.xmusic_server.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class UsernameGenerator {
    private final UserService userService;
    // 大小写字母集合（共52个字符）
    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${app.username-prefix}")
    public String prefix;
    @Value("${app.init-username-length}")
    public int initUsernameLength;

    /**
     * 生成Xid_开头+10位大小写字母混合的用户名
     */
    public String generate() {
        String username;
        do {
            StringBuilder sb = new StringBuilder(prefix);
            for (int i = 0; i < initUsernameLength; i++) {
                int index = RANDOM.nextInt(LETTERS.length());
                sb.append(LETTERS.charAt(index));
            }
            username = sb.toString();
        } while (userService.isUsernameExists(username));
        return username;
    }
}
