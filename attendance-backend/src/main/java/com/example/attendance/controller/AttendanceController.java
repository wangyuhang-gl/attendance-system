package com.example.attendance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.attendance.common.Result;
import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.Employee;
import com.example.attendance.mapper.AttendanceMapper;
import com.example.attendance.mapper.EmployeeMapper;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 考勤打卡 + 查询 */
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceMapper attendanceMapper;
    private final EmployeeMapper employeeMapper;

    public AttendanceController(AttendanceMapper attendanceMapper, EmployeeMapper employeeMapper) {
        this.attendanceMapper = attendanceMapper;
        this.employeeMapper = employeeMapper;
    }

    /** 当前登录员工打卡（上班 / 下班自动判断） */
    @PostMapping("/check-in")
    public Result<Attendance> checkIn(@AuthenticationPrincipal Integer userId) {
        // 简化：先假设 user.id = employee.user_id，真实项目里 Employee 表 user_id 关联
        Employee emp = employeeMapper.selectOne(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getUserId, userId).last("LIMIT 1"));
        if (emp == null) {
            return Result.fail(400, "未找到员工档案，请先补录");
        }
        String today = LocalDate.now().toString();
        Attendance rec = attendanceMapper.selectOne(new LambdaQueryWrapper<Attendance>()
                .eq(Attendance::getEmployeeId, emp.getId())
                .eq(Attendance::getCheckDate, today));
        String now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (rec == null) {
            rec = new Attendance();
            rec.setEmployeeId(emp.getId());
            rec.setCheckDate(today);
            rec.setCheckIn(now);
            rec.setWorkStatus("NORMAL");
            attendanceMapper.insert(rec);
        } else if (rec.getCheckOut() == null) {
            rec.setCheckOut(now);
            attendanceMapper.updateById(rec);
        } else {
            return Result.fail("今日已完成上下班打卡");
        }
        return Result.ok(rec);
    }

    /** 查某人 / 某日期范围的考勤 */
    @GetMapping
    public Result<List<Attendance>> list(
            @RequestParam(required = false) Integer employeeId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Attendance> w = new LambdaQueryWrapper<>();
        if (employeeId != null) w.eq(Attendance::getEmployeeId, employeeId);
        if (startDate != null) w.ge(Attendance::getCheckDate, startDate);
        if (endDate != null) w.le(Attendance::getCheckDate, endDate);
        w.orderByDesc(Attendance::getCheckDate);
        return Result.ok(attendanceMapper.selectList(w));
    }
}
