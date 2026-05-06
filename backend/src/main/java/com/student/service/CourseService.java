package com.student.service;

import com.student.entity.Course;

import java.util.List;

/**
 * 课程服务接口
 */
public interface CourseService {
    
    List<Course> findAll(String keyword, String semester);
    
    List<Course> findAllSimple();
    
    Course findById(Long id);
    
    Course create(Course course);
    
    Course update(Long id, Course course);
    
    void delete(Long id);
}
