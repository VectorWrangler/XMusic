package com.imly.xmusic.server.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.imly.xmusic.server.common.enums.role.RoleCode;
import com.imly.xmusic.server.common.enums.user.UserRoleEnum;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoleInitializer {

    private final RoleMapper roleMapper;

    @EventListener(ApplicationReadyEvent.class)
    public void initDefaultRoles() {
        for (RoleCode roleCode : RoleCode.values()) {
            createRoleIfNotExists(roleCode);
        }
    }

    private void createRoleIfNotExists(RoleCode roleCode) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getCode, roleCode);

        if (roleMapper.selectCount(wrapper) == 0) {
            Role role = new Role();
            role.setCode(roleCode);
            role.setName(roleCode.getDesc());
            role.setCreateTime(LocalDateTime.now());
            role.setUpdateTime(LocalDateTime.now());

            roleMapper.insert(role);
            log.info("✅ 初始化角色：{} ({})", roleCode.getDesc(), roleCode.getCode());
        } else {
            log.debug("角色已存在：{} ({})", roleCode.getDesc(), roleCode.getCode());
        }
    }
}