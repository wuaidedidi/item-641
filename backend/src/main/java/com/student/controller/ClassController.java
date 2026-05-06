package com.student.controller;

import com.student.common.Result;
import com.student.entity.ClassInfo;
import com.student.service.ClassInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级控制器
 */
@RestController
@RequestMapping("/api/classes")
public class ClassController {
    
    @Autowired
    private ClassInfoService classInfoService;
    
    @GetMapping
    public Result<List<ClassInfo>> findAll(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Integer grade) {
        return Result.success(classInfoService.findAll(keyword, grade));
    }
    
    @GetMapping("/simple")
    public Result<List<ClassInfo>> findAllSimple() {
        return Result.success(classInfoService.findAllSimple());
    }
    
    @GetMapping("/{id}")
    public Result<ClassInfo> findById(@PathVariable Long id) {
        return Result.success(classInfoService.findById(id));
    }
    
    @PostMapping
    public Result<ClassInfo> create(@Valid @RequestBody ClassInfo classInfo) {
        return Result.success("创建成功", classInfoService.create(classInfo));
    }
    
    @PutMapping("/{id}")
    public Result<ClassInfo> update(@PathVariable Long id, @RequestBody ClassInfo classInfo) {
        return Result.success("更新成功", classInfoService.update(id, classInfo));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        classInfoService.delete(id);
        return Result.success("删除成功");
    }
}
