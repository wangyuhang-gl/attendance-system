package com.example.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 请假申请 */
@Data
@TableName("biz_leave")
public class Leave {
    @TableId(type = IdType.NONE)
    private Integer id;
    private Integer employeeId;
    private String leaveType;        // PERSONAL / SICK / ANNUAL
    private String startDate;
    private String endDate;
    private String reason;
    private String status;           // PENDING / APPROVED / REJECTED
    private Integer approverId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
