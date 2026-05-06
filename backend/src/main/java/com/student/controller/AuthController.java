package com.student.controller;

import com.student.common.Result;
import com.student.dto.LoginRequest;
import com.student.dto.RegisterRequest;
import com.student.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        logger.info("用户登录请求: {}", request.getUsername());
        Map<String, Object> result = userService.login(request);
        return Result.success("登录成功", result);
    }
    
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("用户注册请求: {}", request.getUsername());
        userService.register(request);
        return Result.success("注册成功");
    }
}
