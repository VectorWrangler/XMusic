package com.imly.xmusic.server.controller.admin

import com.imly.xmusic.server.common.result.PageResult
import com.imly.xmusic.server.common.result.Result
import com.imly.xmusic.server.dto.admin.UserQueryDTO
import com.imly.xmusic.server.dto.admin.UserUpdateDTO
import com.imly.xmusic.server.service.UserService
import com.imly.xmusic.server.vo.admin.UserVO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/admin/users")
@Tag(name = "用户管理")
class UserAdminController(
    private val userService: UserService
) {

    @GetMapping
    @Operation(summary = "获取用户列表（分页）")
    fun pageQuery(@Valid reqDTO: UserQueryDTO): Result<PageResult<UserVO>> {
        println(reqDTO.toString())
        val result = userService.queryUserPage(reqDTO)
        return Result.success(result)
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    fun deleteUser(@PathVariable id: Long): Result<Unit> {
        userService.deleteUser(id)
        return Result.success(Unit)
    }

    @PatchMapping("/{id}")
    @Operation(summary = "更新用户")
    fun updateUser(@PathVariable id: Long, @Valid @RequestBody dto: UserUpdateDTO): Result<Unit> {
        userService.updateUser(id, dto)
        return Result.success(Unit)
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除用户")
    fun batchDeleteUser(@RequestBody ids: List<Long>): Result<Unit> {
        userService.batchDeleteUsers(ids)
        return Result.success(Unit)
    }
}
