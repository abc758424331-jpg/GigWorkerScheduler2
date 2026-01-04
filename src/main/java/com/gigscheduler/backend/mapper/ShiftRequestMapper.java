package com.gigscheduler.backend.mapper;

import com.gigscheduler.backend.entity.ShiftRequest;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface ShiftRequestMapper {

    // 1. 发起申请 (挂单)
    @Insert("INSERT INTO shift_request(shift_id, from_user_id, reason, status) " +
            "VALUES(#{shiftId}, #{fromUserId}, #{reason}, 'PENDING')")
    int insert(ShiftRequest request);

    // 2. 查看交易大厅 (只看没人接的单子 PENDING)
    // 【关键】这里用了 JOIN，把 shift 表的时间和 user 表的姓名查出来，否则前端看不懂
    @Select("SELECT r.id, r.reason, r.create_time, " +
            "s.work_date, s.start_time, s.end_time, " +
            "COALESCE(u.real_name, u.username) as ownerName " +
            "FROM shift_request r " +
            "JOIN shift s ON r.shift_id = s.id " +
            "JOIN user u ON r.from_user_id = u.id " +
            "WHERE r.status = 'PENDING' " +
            "ORDER BY r.create_time DESC")
    List<Map<String, Object>> findAllPending();

    // 3. 查单个申请 (处理时用)
    @Select("SELECT * FROM shift_request WHERE id = #{id}")
    ShiftRequest findById(Integer id);

    // 4. 接单/成交
    // 把状态改成 APPROVED (已成交)，并记录是谁接的单 (toUserId)
    @Update("UPDATE shift_request SET status = #{status}, to_user_id = #{toUserId} " +
            "WHERE id = #{id}")
    void updateStatus(Integer id, Integer toUserId, String status);
}
