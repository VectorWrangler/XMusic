package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.service.RoleService
import com.imly.xmusic.server.vo.admin.RoleVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin/roles")
@Tag(name = "角色管理")
class RoleAdminController(
    private val roleService: RoleService
) {

    @GetMapping
    @Operation(summary = "获取所有角色")
    fun getAllRoles(): Result<List<RoleVO>> {
        return Result.success(roleService.getAllRoles())
    }
}
