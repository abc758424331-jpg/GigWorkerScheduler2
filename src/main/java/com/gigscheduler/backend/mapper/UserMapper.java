package com.gigscheduler.backend.mapper;

import com.gigscheduler.backend.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {

    // 1. 查询所有用户
    @Select("SELECT * FROM user")
    List<User> findAll();

    // 2. 【补回】根据 ID 查用户
    // AttendanceController 报错就是因为缺了这个
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Integer id);

    @Select("SELECT * FROM user WHERE username = #{username} ORDER BY id DESC LIMIT 1")
    User findByUsername(@Param("username") String username);

    // 3. 插入用户 (注册用)
    @Insert("INSERT INTO user(username, password, role, hourly_rate, real_name) " +
            "VALUES(#{username}, #{password}, #{role}, #{hourlyRate}, #{realName})")
    int insert(User user);

    // 4. 统计职位 (给 ECharts 饼图用的)
    @Select("SELECT role as name, COUNT(*) as value FROM user GROUP BY role")
    List<Map<String, Object>> countUserByRole();
}
