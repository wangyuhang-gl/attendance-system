package com.example.attendance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.attendance.common.Result;
import com.example.attendance.entity.Schedule;
import com.example.attendance.mapper.ScheduleMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 排班 */
@RestController
@RequestMapping("/schedules")
public class ScheduleController {

    private final ScheduleMapper scheduleMapper;

    public ScheduleController(ScheduleMapper scheduleMapper) {
        this.scheduleMapper = scheduleMapper;
    }

    /** 批量设置排班（前端日历视图保存时调用） */
    @PostMapping("/batch")
    public Result<Void> batchSave(@RequestBody List<Schedule> schedules) {
        for (Schedule s : schedules) {
            Schedule exist = scheduleMapper.selectOne(new LambdaQueryWrapper<Schedule>()
                    .eq(Schedule::getEmployeeId, s.getEmployeeId())
                    .eq(Schedule::getScheduleDate, s.getScheduleDate()));
            if (exist != null) {
                s.setId(exist.getId());
                scheduleMapper.updateById(s);
            } else {
                scheduleMapper.insert(s);
            }
        }
        return Result.ok();
    }

    /** 查某员工在日期范围内的排班 */
    @GetMapping
    public Result<List<Schedule>> list(
            @RequestParam Integer employeeId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LambdaQueryWrapper<Schedule> w = new LambdaQueryWrapper<>();
        w.eq(Schedule::getEmployeeId, employeeId)
                .ge(Schedule::getScheduleDate, startDate)
                .le(Schedule::getScheduleDate, endDate)
                .orderByAsc(Schedule::getScheduleDate);
        return Result.ok(scheduleMapper.selectList(w));
    }
}
