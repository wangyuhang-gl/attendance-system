package com.example.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 员工档案 */
@Data
@TableName("sys_employee")
public class Employee {
    @TableId(type = IdType.NONE)
    private Integer id;
    private Integer userId;
    private String empNo;            // 工号
    private String realName;
    private String gender;
    private String position;
    private String department;
    private String joinDate;        // YYYY-MM-DD
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
