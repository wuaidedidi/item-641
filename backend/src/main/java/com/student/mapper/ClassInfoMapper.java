package com.student.mapper;

import com.student.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 班级Mapper接口
 */
@Mapper
public interface ClassInfoMapper {
    
    ClassInfo findById(@Param("id") Long id);
    
    List<ClassInfo> findAll(@Param("keyword") String keyword, @Param("grade") Integer grade);
    
    List<ClassInfo> findAllSimple();
    
    int insert(ClassInfo classInfo);
    
    int updateById(ClassInfo classInfo);
    
    int deleteById(@Param("id") Long id);
    
    int countByName(@Param("className") String className, @Param("excludeId") Long excludeId);
    
    int countStudents(@Param("classId") Long classId);
}
