package com.example.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 系统用户（登录用，按角色分：ADMIN / MANAGER / EMPLOYEE） */
@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.NONE)
    private Integer id;
    private String username;
    private String password;        // BCrypt 加密
    private String realName;
    private String role;            // ADMIN / MANAGER / EMPLOYEE
    private String phone;
    private String email;
    private String department;
    private Integer status;         // 1 启用 0 禁用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
