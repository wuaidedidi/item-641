package com.student.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 班级实体类
 */
@Data
public class ClassInfo {
    private Long id;
    private String className;
    private String major;
    private Integer grade;
    private String counselor;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 扩展字段
    private Integer studentCount;
}
