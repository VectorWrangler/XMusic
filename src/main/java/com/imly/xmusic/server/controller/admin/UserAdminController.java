package com.imly.xmusic.server.controller.admin;

import com.imly.xmusic.server.common.result.Result;
import com.imly.xmusic.server.dto.admin.UserQueryDTO;
import com.imly.xmusic.server.service.UserService;
import com.imly.xmusic.server.common.result.PageResult;
import com.imly.xmusic.server.vo.admin.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@Tag(name = "用户管理")
public class UserAdminController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "获取用户列表（分页）")
    public Result<PageResult<UserVO>> pageQuery(@Valid UserQueryDTO reqDTO) {
        System.out.println(reqDTO.toString());
        PageResult<UserVO> result = userService.queryUserPage(reqDTO);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除用户")
    public Result<Void> batchDeleteUser(@RequestBody List<Long> ids) {
        userService.batchDeleteUsers(ids);
        return Result.success();
    }

}
