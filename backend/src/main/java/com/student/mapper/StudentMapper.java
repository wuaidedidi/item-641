package com.student.mapper;

import com.student.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生Mapper接口
 */
@Mapper
public interface StudentMapper {
    
    Student findById(@Param("id") Long id);
    
    Student findByStudentNo(@Param("studentNo") String studentNo);
    
    List<Student> findAll(@Param("keyword") String keyword, @Param("classId") Long classId);
    
    List<Student> findAllSimple();
    
    List<Student> findByClassId(@Param("classId") Long classId);
    
    int insert(Student student);
    
    int updateById(Student student);
    
    int deleteById(@Param("id") Long id);
    
    int countByStudentNo(@Param("studentNo") String studentNo, @Param("excludeId") Long excludeId);
    
    long count(@Param("keyword") String keyword, @Param("classId") Long classId);
}
