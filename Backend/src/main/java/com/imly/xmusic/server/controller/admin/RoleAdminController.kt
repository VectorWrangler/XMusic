package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.enums.role.RoleCode
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.admin.RoleCreateDTO
import com.imly.xmusic.server.dto.admin.RoleUpdateDTO
import com.imly.xmusic.server.entity.Role
import com.imly.xmusic.server.service.RoleService
import com.imly.xmusic.server.vo.admin.RoleVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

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

    @PostMapping
    @Operation(summary = "创建角色")
    fun createRole(@Valid @RequestBody dto: RoleCreateDTO): Result<RoleVO> {
        val role = Role()
        role.code = RoleCode.fromCode(dto.code)
        role.name = dto.name
        roleService.save(role)
        return Result.success(RoleVO.from(role))
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新角色")
    fun updateRole(@PathVariable id: Long, @Valid @RequestBody dto: RoleUpdateDTO): Result<Unit> {
        val role = roleService.getById(id)
        role.name = dto.name
        roleService.updateById(role)
        return Result.success(Unit)
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    fun deleteRole(@PathVariable id: Long): Result<Unit> {
        roleService.deleteRole(id)
        return Result.success(Unit)
    }
}
