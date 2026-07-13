package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.LoginRequest;
import com.shiyou.mes.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "登录认证", description = "使用工号和密码登录系统")
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @Operation(summary = "员工登录", description = "输入工号和密码，登录成功后返回 token、过期时间、员工信息和角色")
    @PostMapping("/login")
    public ResultData login(@RequestBody LoginRequest request) { return ResultData.success(authService.login(request)); }
}
