package io.github.vector_wrangler.xmusic_server.controller;

import io.github.vector_wrangler.xmusic_server.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name="认证接口", description = "用户登录注册等接口")
public class AuthController {

}
