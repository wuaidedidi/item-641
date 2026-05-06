package com.student.service;

import com.student.entity.ClassInfo;

import java.util.List;

/**
 * 班级服务接口
 */
public interface ClassInfoService {
    
    List<ClassInfo> findAll(String keyword, Integer grade);
    
    List<ClassInfo> findAllSimple();
    
    ClassInfo findById(Long id);
    
    ClassInfo create(ClassInfo classInfo);
    
    ClassInfo update(Long id, ClassInfo classInfo);
    
    void delete(Long id);
}
