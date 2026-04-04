package com.imly.xmusic.server.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.imly.xmusic.server.common.enums.user.UserRoleEnum;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoleInitializer implements CommandLineRunner {

    private final RoleMapper roleMapper;

    @Override
    public void run(String... args) {
        initDefaultRoles();
    }

    /**
     * 初始化所有角色
     */
    private void initDefaultRoles() {
        for (UserRoleEnum roleEnum : UserRoleEnum.values()) {
            createRoleIfNotExists(roleEnum);
        }
    }

    /**
     * 如果角色不存在则创建
     */
    private void createRoleIfNotExists(UserRoleEnum roleEnum) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getCode, roleEnum.getValue());

        if (roleMapper.selectCount(wrapper) == 0) {
            Role role = new Role();
            role.setCode(roleEnum.getValue());
            role.setName(roleEnum.getDesc());
            role.setCreateTime(LocalDateTime.now());
            role.setUpdateTime(LocalDateTime.now());

            roleMapper.insert(role);
            log.info("✅ 初始化角色：{} ({})", roleEnum.getDesc(), roleEnum.getValue());
        } else {
            log.debug("角色已存在：{} ({})", roleEnum.getDesc(), roleEnum.getValue());
        }
    }
}