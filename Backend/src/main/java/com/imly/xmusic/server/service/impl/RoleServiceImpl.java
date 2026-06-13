package com.imly.xmusic.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imly.xmusic.server.entity.Role;
import com.imly.xmusic.server.mapper.RoleMapper;
import com.imly.xmusic.server.service.RoleService;
import com.imly.xmusic.server.vo.admin.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper,Role> implements RoleService {


    @Override
    public List<RoleVO> getAllRoles() {
        return RoleVO.from(list());
    }

    @Override
    public void deleteRole(Long id) {
        removeById(id);
    }
}
