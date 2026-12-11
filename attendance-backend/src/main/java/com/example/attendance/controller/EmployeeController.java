package com.example.attendance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.attendance.common.Result;
import com.example.attendance.entity.Employee;
import com.example.attendance.mapper.EmployeeMapper;
import org.springframework.web.bind.annotation.*;

/** 员工档案 CRUD */
@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeMapper employeeMapper;

    public EmployeeController(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    @GetMapping
    public Result<Page<Employee>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department) {
        LambdaQueryWrapper<Employee> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            w.and(q -> q.like(Employee::getRealName, keyword).or()
                    .like(Employee::getEmpNo, keyword));
        }
        if (department != null && !department.isBlank()) {
            w.eq(Employee::getDepartment, department);
        }
        w.orderByDesc(Employee::getId);
        return Result.ok(employeeMapper.selectPage(new Page<>(current, size), w));
    }

    @GetMapping("/{id}")
    public Result<Employee> get(@PathVariable Integer id) {
        return Result.ok(employeeMapper.selectById(id));
    }

    @PostMapping
    public Result<Integer> create(@RequestBody Employee emp) {
        // SQLite 自增主键：insert 后自己 select 一次拿 id
        employeeMapper.insert(emp);
        Integer id = emp.getId();
        if (id == null) {
            // 兜底：按 empNo 回查
            Employee found = employeeMapper.selectOne(new LambdaQueryWrapper<Employee>()
                    .eq(Employee::getEmpNo, emp.getEmpNo()).last("LIMIT 1"));
            id = found != null ? found.getId() : null;
        }
        return Result.ok(id);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Integer id, @RequestBody Employee emp) {
        emp.setId(id);
        employeeMapper.updateById(emp);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        employeeMapper.deleteById(id);
        return Result.ok();
    }
}
