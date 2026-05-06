package com.student.controller;

import com.student.common.Result;
import com.student.dto.PasswordChangeRequest;
import com.student.entity.User;
import com.student.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/me")
    public Result<User> getCurrentUser(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(userService.getCurrentUser(userId));
    }
    
    @PutMapping("/me")
    public Result<User> updateProfile(Authentication authentication, @RequestBody User user) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("更新成功", userService.updateProfile(userId, user));
    }
    
    @PutMapping("/me/password")
    public Result<?> changePassword(Authentication authentication, @Valid @RequestBody PasswordChangeRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        userService.changePassword(userId, request);
        return Result.success("密码修改成功");
    }
    
    @GetMapping
    public Result<List<User>> findAll(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String role) {
        return Result.success(userService.findAll(keyword, role));
    }
    
    @GetMapping("/{id}")
    public Result<User> findById(@PathVariable Long id) {
        return Result.success(userService.findById(id));
    }
    
    @PostMapping
    public Result<User> create(@Valid @RequestBody User user) {
        return Result.success("创建成功", userService.create(user));
    }
    
    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @RequestBody User user) {
        return Result.success("更新成功", userService.update(id, user));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除成功");
    }
}
