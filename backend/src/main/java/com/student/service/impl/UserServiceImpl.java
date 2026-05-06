package com.student.service.impl;

import com.student.dto.LoginRequest;
import com.student.dto.PasswordChangeRequest;
import com.student.dto.RegisterRequest;
import com.student.entity.User;
import com.student.exception.BusinessException;
import com.student.mapper.UserMapper;
import com.student.service.UserService;
import com.student.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public Map<String, Object> login(LoginRequest request) {
        logger.info("用户登录: {}", request.getUsername());
        
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账户已被禁用，请联系管理员");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        
        logger.info("用户 {} 登录成功", user.getUsername());
        return result;
    }
    
    @Override
    @Transactional
    public User register(RegisterRequest request) {
        logger.info("用户注册: {}", request.getUsername());
        
        if (userMapper.countByUsername(request.getUsername(), null) > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole("ADMIN");
        user.setStatus(1);
        
        userMapper.insert(user);
        logger.info("用户 {} 注册成功", user.getUsername());
        
        return sanitizeUser(user);
    }
    
    @Override
    public User getCurrentUser(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return sanitizeUser(user);
    }
    
    @Override
    @Transactional
    public User updateProfile(Long userId, User updateData) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        if (updateData.getNickname() != null) {
            user.setNickname(updateData.getNickname());
        }
        if (updateData.getEmail() != null) {
            user.setEmail(updateData.getEmail());
        }
        if (updateData.getPhone() != null) {
            user.setPhone(updateData.getPhone());
        }
        if (updateData.getAvatar() != null) {
            user.setAvatar(updateData.getAvatar());
        }
        
        userMapper.updateById(user);
        logger.info("用户 {} 更新个人信息成功", user.getUsername());
        
        return sanitizeUser(userMapper.findById(userId));
    }
    
    @Override
    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
        logger.info("用户 {} 修改密码成功", user.getUsername());
    }
    
    @Override
    public List<User> findAll(String keyword, String role) {
        List<User> users = userMapper.findAll(keyword, role);
        users.forEach(this::sanitizeUser);
        return users;
    }
    
    @Override
    public User findById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return sanitizeUser(user);
    }
    
    @Override
    @Transactional
    public User create(User user) {
        if (userMapper.countByUsername(user.getUsername(), null) > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        userMapper.insert(user);
        return sanitizeUser(user);
    }
    
    @Override
    @Transactional
    public User update(Long id, User updateData) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        if (updateData.getUsername() != null && !updateData.getUsername().equals(user.getUsername())) {
            if (userMapper.countByUsername(updateData.getUsername(), id) > 0) {
                throw new BusinessException(400, "用户名已存在");
            }
        }
        
        updateData.setId(id);
        if (updateData.getPassword() != null && !updateData.getPassword().isEmpty()) {
            updateData.setPassword(passwordEncoder.encode(updateData.getPassword()));
        }
        
        userMapper.updateById(updateData);
        return sanitizeUser(userMapper.findById(id));
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        
        if ("ADMIN".equals(user.getRole())) {
            throw new BusinessException(400, "不能删除管理员账户");
        }
        
        userMapper.deleteById(id);
        logger.info("用户 {} 已删除", user.getUsername());
    }
    
    private User sanitizeUser(User user) {
        user.setPassword(null);
        return user;
    }
}
