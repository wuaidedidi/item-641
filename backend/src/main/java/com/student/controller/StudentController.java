package com.student.controller;

import com.student.common.Result;
import com.student.entity.Student;
import com.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生控制器
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping
    public Result<List<Student>> findAll(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Long classId) {
        return Result.success(studentService.findAll(keyword, classId));
    }
    
    @GetMapping("/simple")
    public Result<List<Student>> findAllSimple() {
        return Result.success(studentService.findAllSimple());
    }
    
    @GetMapping("/class/{classId}")
    public Result<List<Student>> findByClassId(@PathVariable Long classId) {
        return Result.success(studentService.findByClassId(classId));
    }
    
    @GetMapping("/{id}")
    public Result<Student> findById(@PathVariable Long id) {
        return Result.success(studentService.findById(id));
    }
    
    @PostMapping
    public Result<Student> create(@Valid @RequestBody Student student) {
        return Result.success("创建成功", studentService.create(student));
    }
    
    @PutMapping("/{id}")
    public Result<Student> update(@PathVariable Long id, @RequestBody Student student) {
        return Result.success("更新成功", studentService.update(id, student));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.success("删除成功");
    }
}
