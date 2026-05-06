package com.student.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类
 */
@Data
public class Course {
    private Long id;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private Integer hours;
    private String teacher;
    private String semester;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 扩展字段
    private Integer enrollCount;
}
