package com.student.controller;

import com.student.common.Result;
import com.student.dto.ScoreRequest;
import com.student.entity.Enrollment;
import com.student.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 选课/成绩控制器
 */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    
    @Autowired
    private EnrollmentService enrollmentService;
    
    @GetMapping
    public Result<List<Enrollment>> findAll(@RequestParam(required = false) Long studentId,
                                             @RequestParam(required = false) Long courseId,
                                             @RequestParam(required = false) String keyword) {
        return Result.success(enrollmentService.findAll(studentId, courseId, keyword));
    }
    
    @GetMapping("/student/{studentId}")
    public Result<List<Enrollment>> findByStudentId(@PathVariable Long studentId) {
        return Result.success(enrollmentService.findByStudentId(studentId));
    }
    
    @GetMapping("/course/{courseId}")
    public Result<List<Enrollment>> findByCourseId(@PathVariable Long courseId) {
        return Result.success(enrollmentService.findByCourseId(courseId));
    }
    
    @GetMapping("/{id}")
    public Result<Enrollment> findById(@PathVariable Long id) {
        return Result.success(enrollmentService.findById(id));
    }
    
    @PostMapping
    public Result<Enrollment> create(@Valid @RequestBody Enrollment enrollment) {
        return Result.success("选课成功", enrollmentService.create(enrollment));
    }
    
    @PutMapping("/{id}/score")
    public Result<?> updateScore(@PathVariable Long id, @RequestBody ScoreRequest request) {
        enrollmentService.updateScore(id, request.getScore());
        return Result.success("成绩录入成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        enrollmentService.delete(id);
        return Result.success("退课成功");
    }
}
