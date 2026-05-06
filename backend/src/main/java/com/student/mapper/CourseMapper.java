package com.student.mapper;

import com.student.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程Mapper接口
 */
@Mapper
public interface CourseMapper {
    
    Course findById(@Param("id") Long id);
    
    Course findByCourseCode(@Param("courseCode") String courseCode);
    
    List<Course> findAll(@Param("keyword") String keyword, @Param("semester") String semester);
    
    List<Course> findAllSimple();
    
    int insert(Course course);
    
    int updateById(Course course);
    
    int deleteById(@Param("id") Long id);
    
    int countByCourseCode(@Param("courseCode") String courseCode, @Param("excludeId") Long excludeId);
    
    int countEnrollments(@Param("courseId") Long courseId);
}
