package com.example.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 考勤打卡记录 */
@Data
@TableName("biz_attendance")
public class Attendance {
    @TableId(type = IdType.NONE)
    private Integer id;
    private Integer employeeId;
    private String checkDate;       // YYYY-MM-DD
    private String checkIn;          // HH:mm:ss
    private String checkOut;         // HH:mm:ss
    private String workStatus;       // NORMAL / LATE / EARLY_LEAVE / ABSENT / LEAVE
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
