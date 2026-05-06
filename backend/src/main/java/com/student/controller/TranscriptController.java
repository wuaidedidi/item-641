package com.student.controller;

import com.student.common.Result;
import com.student.dto.TranscriptDTO;
import com.student.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 成绩单控制器
 */
@RestController
@RequestMapping("/api/transcripts")
public class TranscriptController {
    
    @Autowired
    private EnrollmentService enrollmentService;
    
    @GetMapping("/student/{studentId}")
    public Result<TranscriptDTO> getStudentTranscript(@PathVariable Long studentId) {
        return Result.success(enrollmentService.getTranscriptByStudent(studentId));
    }
    
    @GetMapping("/class/{classId}")
    public Result<List<TranscriptDTO>> getClassTranscripts(@PathVariable Long classId) {
        return Result.success(enrollmentService.getTranscriptsByClass(classId));
    }
}
