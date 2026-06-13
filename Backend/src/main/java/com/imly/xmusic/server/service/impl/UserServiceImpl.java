package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.common.enums.user.LoginType;
import com.imly.xmusic.server.common.enums.user.UserRoleEnum;
import com.imly.xmusic.server.common.enums.user.UserStatus;
import com.imly.xmusic.server.dto.admin.UserQueryDTO;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.entity.User;
import com.imly.xmusic.server.entity.UserRole;
import com.imly.xmusic.server.mapper.RoleMapper;
import com.imly.xmusic.server.mapper.UserMapper;
import com.imly.xmusic.server.mapper.UserRoleMapper;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.common.utils.S3Util;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SimpleUserInfoVO;
import com.imly.xmusic.server.vo.auth.UserInfoVO;
import com.imly.xmusic.server.vo.admin.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    //TODO 后续添加修改用户信息方法时需要处理Cache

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
    @Cacheable(value = "userByIdentifier", key = "#identifier", unless = "#result == null")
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
        // 自动填充会处理 registerTime 和 updateTime
        user.setStatus(UserStatus.NORMAL);
        user.setLoginType(LoginType.SYSTEM);

        boolean saved = save(user);

        if (saved) {
            assignDefaultRole(user.getId());
        }

        return saved;
    }

    private void assignDefaultRole(Long userId) {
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
    @Cacheable(value = "userRoles", key = "#userId", unless = "#result == null || #result.isEmpty()")
    public List<String> getUserRoleCodes(Long userId) {
        return roleMapper.getRoleCodesByUserId(userId);
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除原有角色
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));

        // 添加新角色（createTime 由自动填充处理）
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }

        log.info("用户 {} 角色已更新", userId);
    }

    @Override
    @Transactional
    public void addRole(Long userId, Long roleId) {
        long count = userRoleMapper.selectCount(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
                        .eq(UserRole::getRoleId, roleId)
        );

        if (count == 0) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            // createTime 由自动填充处理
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
    public UserInfoVO getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        List<String> roleCodes = getUserRoleCodes(userId);

        return new UserInfoVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                roleCodes,
                s3Util.generatePresignedUrl(user.getAvatarUrl(), 24),
                user.getLastLoginTime()
        );
    }

    @Override
    @Cacheable(value = "userInfo", key = "#userId", unless = "#result == null")
    public SimpleUserInfoVO getSimpleUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        return new SimpleUserInfoVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                s3Util.generatePresignedUrl(user.getAvatarUrl(), 24)
        );
    }

    @Override
    public boolean updateLastLoginTime(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public PageResult<UserVO> queryUserPage(UserQueryDTO request) {
        // 使用自定义分页查询
        Page<User> page = new Page<>(request.getCurrent(), request.getSize());
        Page<User> userPage = baseMapper.selectUserPageWithRoles(page, request);

        // 转换为 VO
        return new PageResult<>(userPage).map(user ->
                UserVO.fromWithRoles(user, user.getRoleCodes())
        );
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        boolean success = removeById(id);
        if (!success) {
            throw new BusinessException(ErrorCode.USER_DELETE_FAILED);
        }
        log.info("删除用户成功: {}", id);
    }

    @Override
    @Transactional
    public void batchDeleteUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_PARAMETER, "请选择要删除的用户！");
        }
        boolean success = this.removeByIds(ids);
        if (!success) {
            throw new BusinessException(ErrorCode.USER_BATCH_DELETE_FAILED);
        }
        log.info("批量删除用户成功: {}", ids);
    }

    @Override
    @Transactional
    public void updateUser(Long id, com.imly.xmusic.server.dto.admin.UserUpdateDTO dto) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        // 更新用户字段（只更新非 null）
        if (dto.getUsername() != null) user.setUsername(dto.getUsername());
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getStatus() != null) {
            user.setStatus(com.imly.xmusic.server.common.enums.user.UserStatus.fromCode(dto.getStatus()));
        }
        updateById(user);

        // 更新角色（若传了 roleCodes）
        if (dto.getRoleCodes() != null) {
            List<Long> roleIds = new java.util.ArrayList<>();
            for (String code : dto.getRoleCodes()) {
                Role role = roleMapper.selectOne(
                        new LambdaQueryWrapper<Role>().eq(Role::getCode, code));
                if (role != null) {
                    roleIds.add(role.getId());
                }
            }
            assignRoles(id, roleIds);
        }

        log.info("更新用户成功: {}", id);
    }
}