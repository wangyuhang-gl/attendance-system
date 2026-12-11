package com.example.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/** 排班 */
@Data
@TableName("biz_schedule")
public class Schedule {
    @TableId(type = IdType.NONE)
    private Integer id;
    private Integer employeeId;
    private String scheduleDate;     // YYYY-MM-DD
    private String shiftType;        // DAY / NIGHT / REST
    private String startTime;        // HH:mm
    private String endTime;          // HH:mm
    private String remark;
}
