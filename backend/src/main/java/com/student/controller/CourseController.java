package com.student.controller;

import com.student.common.Result;
import com.student.entity.Course;
import com.student.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程控制器
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {
    
    @Autowired
    private CourseService courseService;
    
    @GetMapping
    public Result<List<Course>> findAll(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String semester) {
        return Result.success(courseService.findAll(keyword, semester));
    }
    
    @GetMapping("/simple")
    public Result<List<Course>> findAllSimple() {
        return Result.success(courseService.findAllSimple());
    }
    
    @GetMapping("/{id}")
    public Result<Course> findById(@PathVariable Long id) {
        return Result.success(courseService.findById(id));
    }
    
    @PostMapping
    public Result<Course> create(@Valid @RequestBody Course course) {
        return Result.success("创建成功", courseService.create(course));
    }
    
    @PutMapping("/{id}")
    public Result<Course> update(@PathVariable Long id, @RequestBody Course course) {
        return Result.success("更新成功", courseService.update(id, course));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.success("删除成功");
    }
}
