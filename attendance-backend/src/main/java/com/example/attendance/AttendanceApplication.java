package com.example.attendance;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
@MapperScan("com.example.attendance.mapper")
public class AttendanceApplication {

    public static void main(String[] args) {
        // SQLite 自动创建：JDBC 要求父目录必须预先存在
        File dataDir = new File("./data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
            System.out.println("====== 已创建 data 目录，首次启动将自动建表 ======");
        }
        SpringApplication.run(AttendanceApplication.class, args);
        System.out.println("\n====== 考勤系统后端启动成功 ======");
        System.out.println("接口前缀: http://localhost:8080/api");
        System.out.println("登录接口: POST /api/auth/login");
        System.out.println("默认账号: admin / password");
    }
}
