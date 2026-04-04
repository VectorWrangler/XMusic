package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.enums.user.LoginTypeEnum;
import com.imly.xmusic.server.common.enums.user.UserRoleEnum;
import com.imly.xmusic.server.common.enums.user.UserStatusEnum;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.entity.User;
import com.imly.xmusic.server.entity.UserRole;
import com.imly.xmusic.server.mapper.RoleMapper;
import com.imly.xmusic.server.mapper.UserMapper;
import com.imly.xmusic.server.mapper.UserRoleMapper;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.utils.BusinessExceptionFactory;
import com.imly.xmusic.server.utils.S3Util;
import com.imly.xmusic.server.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Lazy
    @Autowired
    private UserService self;

    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final S3Util s3Util;

    @Override
    public boolean isEmailExists(String email) {
        return lambdaQuery().eq(User::getEmail, email).exists();
    }

    @Override
    public boolean isUsernameExists(String username) {
        return lambdaQuery().eq(User::getUsername, username).exists();
    }

    @Override
    public User getByEmail(String email) {
        return lambdaQuery().eq(User::getEmail, email).one();
    }

    @Override
    public User getByUsername(String username) {
        return lambdaQuery().eq(User::getUsername, username).one();
    }

    @Override
    public User getByIdentifier(String identifier) {
        if (identifier.contains("@")) {
            return getByEmail(identifier);
        } else {
            return getByUsername(identifier);
        }
    }

    @Override
    @Transactional
    public boolean saveWithDefaultRole(User user) {
        LocalDateTime now = LocalDateTime.now();
        user.setRegisterTime(now);
        user.setUpdateTime(now);
        user.setStatus(UserStatusEnum.NORMAL.getValue());
        user.setLoginType(LoginTypeEnum.SYSTEM.getValue());

        boolean saved = save(user);

        if (saved) {
            assignDefaultRole(user.getId());
        }

        return saved;
    }

    private void assignDefaultRole(Long userId) {
        // 使用 MyBatis-Plus 查询
        Role defaultRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getCode, UserRoleEnum.USER.getValue())
        );

        if (defaultRole != null) {
            self.addRole(userId, defaultRole.getId());
        } else {
            log.warn("未找到默认角色：{}", UserRoleEnum.USER.getValue());
        }
    }

    @Override
    public List<Role> getUserRoles(Long userId) {
        return roleMapper.getRolesByUserId(userId);
    }

    @Override
    public List<String> getUserRoleCodes(Long userId) {
        return roleMapper.getRoleCodesByUserId(userId);
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除原有角色
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));

        // 添加新角色
        if (roleIds != null && !roleIds.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            for (Long roleId : roleIds) {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setCreateTime(now);
                userRoleMapper.insert(userRole);
            }
        }

        log.info("用户 {} 角色已更新", userId);
    }

    @Override
    @Transactional
    public void addRole(Long userId, Long roleId) {
        // 检查是否已存在
        long count = userRoleMapper.selectCount(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
                        .eq(UserRole::getRoleId, roleId)
        );

        if (count == 0) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRole.setCreateTime(LocalDateTime.now());
            userRoleMapper.insert(userRole);
            log.info("为用户 {} 添加角色 {}", userId, roleId);
        }
    }

    @Override
    @Transactional
    public void removeRole(Long userId, Long roleId) {
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
                        .eq(UserRole::getRoleId, roleId)
        );
        log.info("为用户 {} 移除角色 {}", userId, roleId);
    }

    @Override
    public boolean hasRole(Long userId, String roleCode) {
        List<String> roleCodes = getUserRoleCodes(userId);
        return roleCodes != null && roleCodes.contains(roleCode);
    }

    @Override
    public User getUserWithRoles(Long userId) {
        User user = getById(userId);
        if (user != null) {
            user.setRoles(getUserRoles(userId));
            user.setRoleCodes(getUserRoleCodes(userId));
        }
        return user;
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        Long userId = getCurrentUserId();

        User user = getById(userId);
        if (user == null) {
            throw BusinessExceptionFactory.userNotExist();
        }

        List<String> roleCodes = getUserRoleCodes(userId);

        String avatarUrl = user.getAvatarUrl();

        return new UserInfoVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                roleCodes,
                s3Util.generatePresignedUrl(avatarUrl, 24),
                user.getLastLoginTime()
        );

    }

    @Override
    public boolean updateLastLoginTime(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        return updateById(user);
    }

    /**
     * 从 SecurityContext 获取当前用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw BusinessExceptionFactory.invalidToken("用户未登录");
        }
        String username = (String) authentication.getPrincipal();
        User user = getByUsername(username);
        return user.getId();
    }
}
