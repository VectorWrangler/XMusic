package com.imly.xmusic.server.service;

import com.imly.xmusic.server.common.enums.user.LoginTypeEnum;
import com.imly.xmusic.server.common.enums.user.UserRoleEnum;
import com.imly.xmusic.server.common.enums.user.UserStatusEnum;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@SpringBootTest
class UserServiceTest {

    @Autowired
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password123");
        testUser.setNickname("测试用户");
        testUser.setStatus(UserStatusEnum.NORMAL.getValue());
        testUser.setLoginType(LoginTypeEnum.SYSTEM.getValue());
        testUser.setRegisterTime(LocalDateTime.now());
        testUser.setUpdateTime(LocalDateTime.now());
    }

    @Test
    void testSaveUser() {
        boolean saved = userService.save(testUser);
        assertThat(saved).isTrue();
        assertThat(testUser.getId()).isNotNull();
    }

    @Test
    void testSaveWithDefaultRole() {
        boolean saved = userService.saveWithDefaultRole(testUser);
        assertThat(saved).isTrue();

        List<String> roles = userService.getUserRoleCodes(testUser.getId());
        assertThat(roles).contains(UserRoleEnum.USER.getValue());
    }

    @Test
    void testIsEmailExists() {
        userService.save(testUser);
        boolean exists = userService.isEmailExists("test@example.com");
        assertThat(exists).isTrue();

        boolean notExists = userService.isEmailExists("nonexist@example.com");
        assertThat(notExists).isFalse();
    }

    @Test
    void testIsUsernameExists() {
        userService.save(testUser);
        boolean exists = userService.isUsernameExists("testuser");
        assertThat(exists).isTrue();
    }

    @Test
    void testGetByEmail() {
        userService.save(testUser);
        User found = userService.getByEmail("test@example.com");
        assertThat(found).isNotNull();
        assertThat(found.getUsername()).isEqualTo("testuser");
    }

    @Test
    void testGetByUsername() {
        userService.save(testUser);
        User found = userService.getByUsername("testuser");
        assertThat(found).isNotNull();
        assertThat(found.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void testGetByIdentifier() {
        userService.save(testUser);

        User byEmail = userService.getByIdentifier("test@example.com");
        assertThat(byEmail).isNotNull();

        User byUsername = userService.getByIdentifier("testuser");
        assertThat(byUsername).isNotNull();
    }

    @Test
    void testGetUserRoles() {
        userService.saveWithDefaultRole(testUser);
        List<Role> roles = userService.getUserRoles(testUser.getId());
        assertThat(roles).isNotEmpty();
        assertThat(roles.get(0).getCode()).isEqualTo(UserRoleEnum.USER.getValue());
    }

    @Test
    void testGetUserRoleCodes() {
        userService.saveWithDefaultRole(testUser);
        List<String> roleCodes = userService.getUserRoleCodes(testUser.getId());
        assertThat(roleCodes).contains(UserRoleEnum.USER.getValue());
    }

    @Test
    void testHasRole() {
        userService.saveWithDefaultRole(testUser);
        boolean hasUserRole = userService.hasRole(testUser.getId(), UserRoleEnum.USER.getValue());
        assertThat(hasUserRole).isTrue();

        boolean hasAdminRole = userService.hasRole(testUser.getId(), UserRoleEnum.ADMIN.getValue());
        assertThat(hasAdminRole).isFalse();
    }

    @Test
    void testUpdateLastLoginTime() {
        userService.save(testUser);
        boolean updated = userService.updateLastLoginTime(testUser.getId());
        assertThat(updated).isTrue();

        User updatedUser = userService.getById(testUser.getId());
        assertThat(updatedUser.getLastLoginTime()).isNotNull();
    }
}