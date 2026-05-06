package com.student.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课/成绩实体类
 */
@Data
public class Enrollment {
    private Long id;
    private Long studentId;
    private Long courseId;
    private BigDecimal score;
    private String gradeLevel;
    private LocalDateTime enrollTime;
    private LocalDateTime scoreTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 扩展字段
    private String studentNo;
    private String studentName;
    private String className;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private String teacher;
    private String semester;
}
