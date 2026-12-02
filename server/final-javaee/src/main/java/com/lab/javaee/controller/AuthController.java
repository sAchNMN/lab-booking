package com.lab.javaee.controller;

import com.lab.common.api.Result;
import com.lab.common.dto.LoginDTO;
import com.lab.common.dto.RegisterDTO;
import com.lab.common.entity.User;
import com.lab.common.vo.LoginVO;
import com.lab.javaee.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO dto) {
        return Result.ok("登录成功", authService.login(dto));
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.ok("注册成功，请登录", null);
    }

    @GetMapping("/profile")
    public Result<User> profile() {
        return Result.ok(authService.currentUser());
    }
}
