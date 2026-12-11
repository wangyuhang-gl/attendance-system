package com.example.attendance.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyBatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件，指定 SQLite 方言避免生成 LIMIT ? OFFSET ? 以外的语句
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.SQLITE);
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }
}
