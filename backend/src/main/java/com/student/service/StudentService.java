package com.student.service;

import com.student.entity.Student;

import java.util.List;

/**
 * 学生服务接口
 */
public interface StudentService {
    
    List<Student> findAll(String keyword, Long classId);
    
    List<Student> findAllSimple();
    
    List<Student> findByClassId(Long classId);
    
    Student findById(Long id);
    
    Student create(Student student);
    
    Student update(Long id, Student student);
    
    void delete(Long id);
}
