package com.example.attendance.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.attendance.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {}
