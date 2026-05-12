package com.planetlive.controller;

import com.planetlive.common.response.Result;
import com.planetlive.dto.LoginDTO;
import com.planetlive.dto.RegisterDTO;
import com.planetlive.dto.UserUpdateDTO;
import com.planetlive.service.AuthService;
import com.planetlive.vo.TokenVO;
import com.planetlive.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<TokenVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success("登录成功", authService.login(dto));
    }

    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success("注册成功", null);
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success("登出成功", null);
    }

    @Operation(summary = "当前用户")
    @GetMapping("/info")
    public Result<UserVO> info() {
        return Result.success(authService.getCurrentUser());
    }

    @Operation(summary = "更新资料")
    @PutMapping("/info")
    public Result<UserVO> update(@Valid @RequestBody UserUpdateDTO dto) {
        return Result.success("更新成功", authService.updateCurrentUser(dto));
    }
}
