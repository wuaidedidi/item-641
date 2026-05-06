package com.student.service.impl;

import com.student.entity.Student;
import com.student.exception.BusinessException;
import com.student.mapper.EnrollmentMapper;
import com.student.mapper.StudentMapper;
import com.student.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学生服务实现类
 */
@Service
public class StudentServiceImpl implements StudentService {
    
    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private EnrollmentMapper enrollmentMapper;
    
    @Override
    public List<Student> findAll(String keyword, Long classId) {
        return studentMapper.findAll(keyword, classId);
    }
    
    @Override
    public List<Student> findAllSimple() {
        return studentMapper.findAllSimple();
    }
    
    @Override
    public List<Student> findByClassId(Long classId) {
        return studentMapper.findByClassId(classId);
    }
    
    @Override
    public Student findById(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        return student;
    }
    
    @Override
    @Transactional
    public Student create(Student student) {
        if (studentMapper.countByStudentNo(student.getStudentNo(), null) > 0) {
            throw new BusinessException(400, "学号已存在");
        }
        
        studentMapper.insert(student);
        logger.info("创建学生成功: {} - {}", student.getStudentNo(), student.getName());
        return studentMapper.findById(student.getId());
    }
    
    @Override
    @Transactional
    public Student update(Long id, Student updateData) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        
        if (updateData.getStudentNo() != null && !updateData.getStudentNo().equals(student.getStudentNo())) {
            if (studentMapper.countByStudentNo(updateData.getStudentNo(), id) > 0) {
                throw new BusinessException(400, "学号已存在");
            }
        }
        
        updateData.setId(id);
        studentMapper.updateById(updateData);
        logger.info("更新学生成功: {}", id);
        return studentMapper.findById(id);
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        
        // 先删除选课记录
        enrollmentMapper.deleteByStudentId(id);
        studentMapper.deleteById(id);
        logger.info("删除学生成功: {} - {}", student.getStudentNo(), student.getName());
    }
}
