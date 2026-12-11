package com.example.attendance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.attendance.common.Result;
import com.example.attendance.entity.Leave;
import com.example.attendance.mapper.LeaveMapper;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 请假申请 + 审批 */
@RestController
@RequestMapping("/leaves")
public class LeaveController {

    private final LeaveMapper leaveMapper;

    public LeaveController(LeaveMapper leaveMapper) {
        this.leaveMapper = leaveMapper;
    }

    /** 员工提交请假申请 */
    @PostMapping
    public Result<Integer> apply(@RequestBody Leave leave) {
        leave.setStatus("PENDING");
        leaveMapper.insert(leave);
        return Result.ok(leave.getId());
    }

    /** 审批（管理员 / 经理） */
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Integer id,
                                @RequestParam boolean approved,
                                @AuthenticationPrincipal Integer approverId) {
        Leave leave = leaveMapper.selectById(id);
        if (leave == null) return Result.fail("申请不存在");
        leave.setStatus(approved ? "APPROVED" : "REJECTED");
        leave.setApproverId(approverId);
        leaveMapper.updateById(leave);
        return Result.ok();
    }

    /** 查询（管理员看全部，员工看自己） */
    @GetMapping
    public Result<List<Leave>> list(
            @RequestParam(required = false) Integer employeeId,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Leave> w = new LambdaQueryWrapper<>();
        if (employeeId != null) w.eq(Leave::getEmployeeId, employeeId);
        if (status != null) w.eq(Leave::getStatus, status);
        w.orderByDesc(Leave::getCreatedAt);
        return Result.ok(leaveMapper.selectList(w));
    }
}
