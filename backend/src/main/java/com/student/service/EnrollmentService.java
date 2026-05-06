package com.student.service;

import com.student.dto.TranscriptDTO;
import com.student.entity.Enrollment;

import java.math.BigDecimal;
import java.util.List;

/**
 * 选课/成绩服务接口
 */
public interface EnrollmentService {
    
    List<Enrollment> findAll(Long studentId, Long courseId, String keyword);
    
    List<Enrollment> findByStudentId(Long studentId);
    
    List<Enrollment> findByCourseId(Long courseId);
    
    Enrollment findById(Long id);
    
    Enrollment create(Enrollment enrollment);
    
    void updateScore(Long id, BigDecimal score);
    
    void delete(Long id);
    
    TranscriptDTO getTranscriptByStudent(Long studentId);
    
    List<TranscriptDTO> getTranscriptsByClass(Long classId);
}
