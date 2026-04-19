package com.imly.xmusic.server.controller.admin;

import com.imly.xmusic.server.dto.R;
import com.imly.xmusic.server.service.RoleService;
import com.imly.xmusic.server.vo.PageResult;
import com.imly.xmusic.server.vo.admin.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/roles")
@Tag(name="角色管理")
public class RoleAdminController {

    private final RoleService roleService;

    @GetMapping
    @Operation(summary = "获取所有角色")
    public R<List<RoleVO>> getAllRoles() {
        return R.success(roleService.getAllRoles());
    }



}
