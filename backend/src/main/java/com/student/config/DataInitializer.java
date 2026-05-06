package com.student.config;

import com.student.entity.User;
import com.student.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 确保admin账户密码正确
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("开始检查管理员账户...");
        
        User admin = userMapper.findByUsername("admin");
        if (admin != null) {
            // 检查密码是否正确，如果不正确则更新
            if (!passwordEncoder.matches("123456", admin.getPassword())) {
                logger.info("更新管理员账户密码...");
                admin.setPassword(passwordEncoder.encode("123456"));
                userMapper.updateById(admin);
                logger.info("管理员账户密码已更新");
            } else {
                logger.info("管理员账户密码正确");
            }
        } else {
            logger.info("创建管理员账户...");
            User newAdmin = new User();
            newAdmin.setUsername("admin");
            newAdmin.setPassword(passwordEncoder.encode("123456"));
            newAdmin.setNickname("系统管理员");
            newAdmin.setRole("ADMIN");
            newAdmin.setStatus(1);
            userMapper.insert(newAdmin);
            logger.info("管理员账户已创建");
        }
        
        logger.info("数据初始化完成");
    }
}
