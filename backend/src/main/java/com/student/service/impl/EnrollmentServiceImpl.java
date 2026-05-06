package com.student.service.impl;

import com.student.dto.TranscriptDTO;
import com.student.entity.Enrollment;
import com.student.entity.Student;
import com.student.exception.BusinessException;
import com.student.mapper.EnrollmentMapper;
import com.student.mapper.StudentMapper;
import com.student.service.EnrollmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 选课/成绩服务实现类
 */
@Service
public class EnrollmentServiceImpl implements EnrollmentService {
    
    private static final Logger logger = LoggerFactory.getLogger(EnrollmentServiceImpl.class);
    
    @Autowired
    private EnrollmentMapper enrollmentMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Override
    public List<Enrollment> findAll(Long studentId, Long courseId, String keyword) {
        return enrollmentMapper.findAll(studentId, courseId, keyword);
    }
    
    @Override
    public List<Enrollment> findByStudentId(Long studentId) {
        return enrollmentMapper.findByStudentId(studentId);
    }
    
    @Override
    public List<Enrollment> findByCourseId(Long courseId) {
        return enrollmentMapper.findByCourseId(courseId);
    }
    
    @Override
    public Enrollment findById(Long id) {
        Enrollment enrollment = enrollmentMapper.findById(id);
        if (enrollment == null) {
            throw new BusinessException(404, "选课记录不存在");
        }
        return enrollment;
    }
    
    @Override
    @Transactional
    public Enrollment create(Enrollment enrollment) {
        if (enrollmentMapper.countByStudentAndCourse(enrollment.getStudentId(), enrollment.getCourseId(), null) > 0) {
            throw new BusinessException(400, "该学生已选择此课程");
        }
        
        enrollmentMapper.insert(enrollment);
        logger.info("创建选课记录成功: 学生ID={}, 课程ID={}", enrollment.getStudentId(), enrollment.getCourseId());
        return enrollmentMapper.findById(enrollment.getId());
    }
    
    @Override
    @Transactional
    public void updateScore(Long id, BigDecimal score) {
        Enrollment enrollment = enrollmentMapper.findById(id);
        if (enrollment == null) {
            throw new BusinessException(404, "选课记录不存在");
        }
        
        String gradeLevel = calculateGradeLevel(score);
        enrollmentMapper.updateScore(id, score, gradeLevel);
        logger.info("更新成绩成功: ID={}, 成绩={}, 等级={}", id, score, gradeLevel);
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        Enrollment enrollment = enrollmentMapper.findById(id);
        if (enrollment == null) {
            throw new BusinessException(404, "选课记录不存在");
        }
        
        enrollmentMapper.deleteById(id);
        logger.info("删除选课记录成功: ID={}", id);
    }
    
    @Override
    public TranscriptDTO getTranscriptByStudent(Long studentId) {
        Student student = studentMapper.findById(studentId);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        
        List<Enrollment> enrollments = enrollmentMapper.findByStudentId(studentId);
        return buildTranscript(student, enrollments);
    }
    
    @Override
    public List<TranscriptDTO> getTranscriptsByClass(Long classId) {
        List<Student> students = studentMapper.findByClassId(classId);
        List<Enrollment> allEnrollments = enrollmentMapper.findByClassId(classId);
        
        // 按学生分组
        Map<Long, List<Enrollment>> enrollmentMap = allEnrollments.stream()
                .collect(Collectors.groupingBy(Enrollment::getStudentId));
        
        List<TranscriptDTO> transcripts = new ArrayList<>();
        for (Student student : students) {
            List<Enrollment> studentEnrollments = enrollmentMap.getOrDefault(student.getId(), new ArrayList<>());
            transcripts.add(buildTranscript(student, studentEnrollments));
        }
        
        return transcripts;
    }
    
    /**
     * 构建成绩单
     */
    private TranscriptDTO buildTranscript(Student student, List<Enrollment> enrollments) {
        TranscriptDTO transcript = new TranscriptDTO();
        transcript.setStudentId(student.getId());
        transcript.setStudentNo(student.getStudentNo());
        transcript.setStudentName(student.getName());
        transcript.setClassName(student.getClassName());
        transcript.setMajor(student.getMajor());
        
        List<TranscriptDTO.CourseScore> courseScores = new ArrayList<>();
        BigDecimal totalCredit = BigDecimal.ZERO;
        BigDecimal totalGradePoints = BigDecimal.ZERO;
        
        for (Enrollment enrollment : enrollments) {
            TranscriptDTO.CourseScore courseScore = new TranscriptDTO.CourseScore();
            courseScore.setCourseCode(enrollment.getCourseCode());
            courseScore.setCourseName(enrollment.getCourseName());
            courseScore.setCredit(enrollment.getCredit());
            courseScore.setTeacher(enrollment.getTeacher());
            courseScore.setSemester(enrollment.getSemester());
            courseScore.setScore(enrollment.getScore());
            courseScore.setGradeLevel(enrollment.getGradeLevel());
            
            if (enrollment.getScore() != null && enrollment.getCredit() != null) {
                BigDecimal gradePoint = calculateGradePoint(enrollment.getScore());
                courseScore.setGradePoint(gradePoint);
                
                totalCredit = totalCredit.add(enrollment.getCredit());
                totalGradePoints = totalGradePoints.add(gradePoint.multiply(enrollment.getCredit()));
            }
            
            courseScores.add(courseScore);
        }
        
        transcript.setCourses(courseScores);
        transcript.setTotalCredit(totalCredit);
        
        // 计算GPA
        if (totalCredit.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal gpa = totalGradePoints.divide(totalCredit, 2, RoundingMode.HALF_UP);
            transcript.setGpa(gpa);
        } else {
            transcript.setGpa(BigDecimal.ZERO);
        }
        
        return transcript;
    }
    
    /**
     * 计算成绩等级
     */
    private String calculateGradeLevel(BigDecimal score) {
        if (score == null) {
            return null;
        }
        
        double s = score.doubleValue();
        if (s >= 90) {
            return "优秀";
        } else if (s >= 80) {
            return "良好";
        } else if (s >= 70) {
            return "中等";
        } else if (s >= 60) {
            return "及格";
        } else {
            return "不及格";
        }
    }
    
    /**
     * 计算绩点 (4.0制)
     */
    private BigDecimal calculateGradePoint(BigDecimal score) {
        if (score == null) {
            return BigDecimal.ZERO;
        }
        
        double s = score.doubleValue();
        if (s >= 90) {
            return new BigDecimal("4.0");
        } else if (s >= 85) {
            return new BigDecimal("3.7");
        } else if (s >= 82) {
            return new BigDecimal("3.3");
        } else if (s >= 78) {
            return new BigDecimal("3.0");
        } else if (s >= 75) {
            return new BigDecimal("2.7");
        } else if (s >= 72) {
            return new BigDecimal("2.3");
        } else if (s >= 68) {
            return new BigDecimal("2.0");
        } else if (s >= 64) {
            return new BigDecimal("1.5");
        } else if (s >= 60) {
            return new BigDecimal("1.0");
        } else {
            return BigDecimal.ZERO;
        }
    }
}
