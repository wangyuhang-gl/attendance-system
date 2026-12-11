package com.example.attendance.controller;

import com.example.attendance.common.Result;
import com.example.attendance.dto.LoginRequest;
import com.example.attendance.dto.TokenResponse;
import com.example.attendance.entity.User;
import com.example.attendance.mapper.UserMapper;
import com.example.attendance.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/** 登录认证（路径 /api/auth/xxx，context-path 已统一加 /api） */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    public AuthController(AuthService authService, UserMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;
    }

    @PostMapping("/login")
    public Result<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    /** 用已有 token 查询当前用户信息 */
    @GetMapping("/current")
    public Result<Map<String, Object>> current(@AuthenticationPrincipal Integer userId) {
        User u = userMapper.selectById(userId);
        if (u == null) return Result.fail("用户不存在");
        Map<String, Object> info = new HashMap<>();
        info.put("id", u.getId());
        info.put("username", u.getUsername());
        info.put("realName", u.getRealName());
        info.put("role", u.getRole());
        info.put("phone", u.getPhone());
        info.put("email", u.getEmail());
        info.put("department", u.getDepartment());
        return Result.ok(info);
    }
}
