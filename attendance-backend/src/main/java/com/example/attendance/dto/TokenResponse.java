package com.example.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
    private String token;
    private String tokenType = "Bearer";
    private long expiresIn;     // 秒
    private Integer userId;
    private String username;
    private String realName;
    private String role;
    private String department;

    public TokenResponse(String token, long expiresIn, Integer userId, String username,
                         String realName, String role, String department) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.role = role;
        this.department = department;
    }
}
