package com.gigscheduler.backend.mapper;

import com.gigscheduler.backend.entity.Attendance;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface AttendanceMapper {
    // 插入一条打卡记录
    @Insert("INSERT INTO attendance(user_id, work_date, start_time, end_time, duration, earnings) " +
            "VALUES(#{userId}, #{workDate}, #{startTime}, #{endTime}, #{duration}, #{earnings})")
    int insert(Attendance attendance);

    // 查询所有打卡记录
    @Select("SELECT * FROM attendance")
    List<Attendance> findAll();
}