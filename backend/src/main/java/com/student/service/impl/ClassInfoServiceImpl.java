package com.student.service.impl;

import com.student.entity.ClassInfo;
import com.student.exception.BusinessException;
import com.student.mapper.ClassInfoMapper;
import com.student.service.ClassInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 班级服务实现类
 */
@Service
public class ClassInfoServiceImpl implements ClassInfoService {
    
    private static final Logger logger = LoggerFactory.getLogger(ClassInfoServiceImpl.class);
    
    @Autowired
    private ClassInfoMapper classInfoMapper;
    
    @Override
    public List<ClassInfo> findAll(String keyword, Integer grade) {
        return classInfoMapper.findAll(keyword, grade);
    }
    
    @Override
    public List<ClassInfo> findAllSimple() {
        return classInfoMapper.findAllSimple();
    }
    
    @Override
    public ClassInfo findById(Long id) {
        ClassInfo classInfo = classInfoMapper.findById(id);
        if (classInfo == null) {
            throw new BusinessException(404, "班级不存在");
        }
        return classInfo;
    }
    
    @Override
    @Transactional
    public ClassInfo create(ClassInfo classInfo) {
        if (classInfoMapper.countByName(classInfo.getClassName(), null) > 0) {
            throw new BusinessException(400, "班级名称已存在");
        }
        
        classInfoMapper.insert(classInfo);
        logger.info("创建班级成功: {}", classInfo.getClassName());
        return classInfo;
    }
    
    @Override
    @Transactional
    public ClassInfo update(Long id, ClassInfo updateData) {
        ClassInfo classInfo = classInfoMapper.findById(id);
        if (classInfo == null) {
            throw new BusinessException(404, "班级不存在");
        }
        
        if (updateData.getClassName() != null && !updateData.getClassName().equals(classInfo.getClassName())) {
            if (classInfoMapper.countByName(updateData.getClassName(), id) > 0) {
                throw new BusinessException(400, "班级名称已存在");
            }
        }
        
        updateData.setId(id);
        classInfoMapper.updateById(updateData);
        logger.info("更新班级成功: {}", id);
        return classInfoMapper.findById(id);
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        ClassInfo classInfo = classInfoMapper.findById(id);
        if (classInfo == null) {
            throw new BusinessException(404, "班级不存在");
        }
        
        int studentCount = classInfoMapper.countStudents(id);
        if (studentCount > 0) {
            throw new BusinessException(400, "该班级下还有 " + studentCount + " 名学生，无法删除。如需删除此班级，请先将班级内的学生转移或删除");
        }
        
        classInfoMapper.deleteById(id);
        logger.info("删除班级成功: {}", classInfo.getClassName());
    }
}
