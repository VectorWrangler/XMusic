package io.github.vector_wrangler.xmusic_server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.github.vector_wrangler.xmusic_server.entity.User;

public interface UserService extends IService<User> {
    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 是否存在
     */
    boolean isUsernameExists(String username);

    /**
     * 检查邮箱是否已存在
     * @param email 邮箱
     * @return 是否存在
     */
    boolean isEmailExists(String email);
}
