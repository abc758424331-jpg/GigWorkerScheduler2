package com.gigscheduler.backend.mapper;

import com.gigscheduler.backend.dto.ShiftDTO;
import com.gigscheduler.backend.entity.Shift;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Mapper
public interface ShiftMapper {

    // 1. 查所有
    @Select("SELECT * FROM shift")
    List<Shift> findAll();

    // 2. 查所有+带名字
    @Select("SELECT s.*, u.real_name as realName, u.username " +
            "FROM shift s LEFT JOIN user u ON s.user_id = u.id")
    List<ShiftDTO> findAllWithNames();

    @Select("SELECT s.*, u.real_name as realName, u.username " +
            "FROM shift s LEFT JOIN user u ON s.user_id = u.id " +
            "WHERE s.user_id = #{userId}")
    List<ShiftDTO> findByUserWithNames(@Param("userId") Integer userId);

    // 3. 增加排班
    @Insert("INSERT INTO shift(user_id, work_date, start_time, end_time, status) " +
            "VALUES(#{userId}, #{workDate}, #{startTime}, #{endTime}, #{status})")
    int insert(Shift shift);

    // 4. 【修复】检查冲突
    // 这里的名字改成了 countConflict，参数类型改成了 LocalDate/LocalTime
    // 这样 ShiftController 就不会报错了
    @Select("SELECT COUNT(*) FROM shift " +
            "WHERE user_id = #{userId} AND work_date = #{date} " +
            "AND ((start_time < #{end} AND end_time > #{start}))")
    int countConflict(@Param("userId") Integer userId,
                      @Param("date") LocalDate date,
                      @Param("start") LocalTime start,
                      @Param("end") LocalTime end);

    // 5. 移交排班 (新功能)
    @Update("UPDATE shift SET user_id = #{newUserId} WHERE id = #{shiftId}")
    void changeShiftOwner(Integer shiftId, Integer newUserId);

    @Select("SELECT * FROM shift WHERE id = #{id}")
    Shift findById(Integer id);
}
