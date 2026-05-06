package com.student.service.impl;

import com.student.entity.Course;
import com.student.exception.BusinessException;
import com.student.mapper.CourseMapper;
import com.student.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程服务实现类
 */
@Service
public class CourseServiceImpl implements CourseService {
    
    private static final Logger logger = LoggerFactory.getLogger(CourseServiceImpl.class);
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Override
    public List<Course> findAll(String keyword, String semester) {
        return courseMapper.findAll(keyword, semester);
    }
    
    @Override
    public List<Course> findAllSimple() {
        return courseMapper.findAllSimple();
    }
    
    @Override
    public Course findById(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        return course;
    }
    
    @Override
    @Transactional
    public Course create(Course course) {
        if (courseMapper.countByCourseCode(course.getCourseCode(), null) > 0) {
            throw new BusinessException(400, "课程代码已存在");
        }
        
        courseMapper.insert(course);
        logger.info("创建课程成功: {} - {}", course.getCourseCode(), course.getCourseName());
        return course;
    }
    
    @Override
    @Transactional
    public Course update(Long id, Course updateData) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        
        if (updateData.getCourseCode() != null && !updateData.getCourseCode().equals(course.getCourseCode())) {
            if (courseMapper.countByCourseCode(updateData.getCourseCode(), id) > 0) {
                throw new BusinessException(400, "课程代码已存在");
            }
        }
        
        updateData.setId(id);
        courseMapper.updateById(updateData);
        logger.info("更新课程成功: {}", id);
        return courseMapper.findById(id);
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        
        int enrollCount = courseMapper.countEnrollments(id);
        if (enrollCount > 0) {
            throw new BusinessException(400, "该课程有 " + enrollCount + " 条选课记录，无法删除");
        }
        
        courseMapper.deleteById(id);
        logger.info("删除课程成功: {} - {}", course.getCourseCode(), course.getCourseName());
    }
}
