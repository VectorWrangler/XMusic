package io.github.vector_wrangler.xmusic_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.vector_wrangler.xmusic_server.entity.User;
import io.github.vector_wrangler.xmusic_server.mapper.UserMapper;
import io.github.vector_wrangler.xmusic_server.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Override
    public boolean isUsernameExists(String username) {
        return lambdaQuery().eq(User::getUsername, username).count() > 0;
    }

    @Override
    public boolean isEmailExists(String email) {
        return lambdaQuery().eq(User::getEmail,email).count() > 0;
    }
}
