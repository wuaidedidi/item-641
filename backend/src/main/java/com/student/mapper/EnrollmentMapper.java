package com.student.mapper;

import com.student.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 选课/成绩Mapper接口
 */
@Mapper
public interface EnrollmentMapper {
    
    Enrollment findById(@Param("id") Long id);
    
    List<Enrollment> findAll(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("keyword") String keyword);
    
    List<Enrollment> findByStudentId(@Param("studentId") Long studentId);
    
    List<Enrollment> findByCourseId(@Param("courseId") Long courseId);
    
    List<Enrollment> findByClassId(@Param("classId") Long classId);
    
    int insert(Enrollment enrollment);
    
    int updateScore(@Param("id") Long id, @Param("score") BigDecimal score, @Param("gradeLevel") String gradeLevel);
    
    int deleteById(@Param("id") Long id);
    
    int deleteByStudentId(@Param("studentId") Long studentId);
    
    int countByStudentAndCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("excludeId") Long excludeId);
}
