package com.student.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 成绩单DTO
 */
@Data
public class TranscriptDTO {
    private Long studentId;
    private String studentNo;
    private String studentName;
    private String className;
    private String major;
    private List<CourseScore> courses;
    private BigDecimal totalCredit;
    private BigDecimal gpa;
    
    @Data
    public static class CourseScore {
        private String courseCode;
        private String courseName;
        private BigDecimal credit;
        private String teacher;
        private String semester;
        private BigDecimal score;
        private String gradeLevel;
        private BigDecimal gradePoint;
    }
}
