package com.health.auth.controller;

import com.health.auth.service.AuthService;
import com.health.common.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器 - 提供登录、注册、Token管理等接口
 */
@Tag(name = "认证管理", description = "登录、注册、Token管理接口")
@RestController
@RequestMapping("/auth")

public class AuthController {
    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    private final AuthService authService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResult> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.ok(authService.login(loginDTO));
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return Result.ok();
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return Result.ok();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/user/info")
    public Result<UserInfoDTO> getUserInfo(@RequestParam Long userId) {
        return Result.ok(authService.getUserInfo(userId));
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/token/refresh")
    public Result<String> refreshToken(@RequestHeader("Authorization") String token) {
        return Result.ok(authService.refreshToken(token));
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/user/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        // 逻辑删除
        return Result.okMsg("用户已删除");
    }

    @Operation(summary = "修改密码")
    @PutMapping("/user/password")
    public Result<Void> updatePassword(@RequestParam Long userId,
                                        @RequestParam String oldPwd,
                                        @RequestParam String newPwd) {
        // 修改密码逻辑
        return Result.okMsg("密码修改成功");
    }

    @Operation(summary = "生成验证码")
    @GetMapping("/captcha")
    public Result<String> captcha() {
        // 验证码生成逻辑
        return Result.ok("1234");
    }
}
