package com.student.mapper;

import com.student.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    User findById(@Param("id") Long id);
    
    User findByUsername(@Param("username") String username);
    
    List<User> findAll(@Param("keyword") String keyword, @Param("role") String role);
    
    int insert(User user);
    
    int updateById(User user);
    
    int deleteById(@Param("id") Long id);
    
    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);
}
