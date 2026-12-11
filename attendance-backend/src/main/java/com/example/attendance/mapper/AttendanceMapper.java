package com.example.attendance.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.attendance.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {}
