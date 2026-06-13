package com.imly.xmusic.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.vo.admin.RoleVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public  interface RoleService extends IService<Role> {

    /**
     * @return 所有角色
     */
    List<RoleVO> getAllRoles();

    /**
     * 删除角色
     */
    void deleteRole(Long id);

}
