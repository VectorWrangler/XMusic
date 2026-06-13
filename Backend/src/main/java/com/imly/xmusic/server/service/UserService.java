package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.dto.admin.UserQueryDTO;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.entity.User;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.SimpleUserInfoVO;
import com.imly.xmusic.server.vo.auth.UserInfoVO;
import com.imly.xmusic.server.vo.admin.UserVO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 检查邮箱是否存在
     */
    boolean isEmailExists(String email);

    /**
     * 检查用户名是否存在
     */
    boolean isUsernameExists(String username);

    /**
     * 根据邮箱查询用户
     */
    User getByEmail(String email);

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);

    /**
     * 根据标识符查询用户（自动判断是邮箱还是用户名）
     */
    User getByIdentifier(String identifier);

    /**
     * 保存用户并分配默认角色（普通用户）
     */
    boolean saveWithDefaultRole(User user);

    /**
     * 获取用户的所有角色
     */
    List<Role> getUserRoles(Long userId);

    /**
     * 获取用户的所有角色代码列表
     */
    List<String> getUserRoleCodes(Long userId);

    /**
     * 分配角色（覆盖原有角色）
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 添加单个角色
     */
    void addRole(Long userId, Long roleId);

    /**
     * 移除单个角色
     */
    void removeRole(Long userId, Long roleId);

    /**
     * 检查用户是否拥有指定角色
     */
    boolean hasRole(Long userId, String roleCode);

    /**
     * 获取用户完整信息（包含角色列表）
     */
    User getUserWithRoles(Long userId);

    UserInfoVO getUserInfo(Long userId);

    SimpleUserInfoVO getSimpleUserInfo(Long userId);

    /**
     * 更新用户最后登录时间
     */
    boolean updateLastLoginTime(Long userId);

    PageResult<UserVO> queryUserPage(UserQueryDTO request);

    /**
     * 更新用户信息（只更新非 null 字段）
     * @param id 用户ID
     * @param dto 更新数据
     */
    void updateUser(Long id, com.imly.xmusic.server.dto.admin.UserUpdateDTO dto);

    /**
     * 物理删除用户
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 物理批量删除用户
     * @param ids 用户ID列表
     */
    void batchDeleteUsers(List<Long> ids);
}
