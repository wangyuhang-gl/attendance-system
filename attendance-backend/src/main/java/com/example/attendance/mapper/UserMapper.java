package com.example.attendance.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.attendance.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {}
