package com.student.service;

import com.student.dto.LoginRequest;
import com.student.dto.PasswordChangeRequest;
import com.student.dto.RegisterRequest;
import com.student.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService {
    
    Map<String, Object> login(LoginRequest request);
    
    User register(RegisterRequest request);
    
    User getCurrentUser(Long userId);
    
    User updateProfile(Long userId, User user);
    
    void changePassword(Long userId, PasswordChangeRequest request);
    
    List<User> findAll(String keyword, String role);
    
    User findById(Long id);
    
    User create(User user);
    
    User update(Long id, User user);
    
    void delete(Long id);
}
