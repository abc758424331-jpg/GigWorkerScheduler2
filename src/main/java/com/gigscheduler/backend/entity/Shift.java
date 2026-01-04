package com.gigscheduler.backend.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class Shift {
    private Integer id;
    private Integer userId;     // 员工ID
    private LocalDate workDate; // 日期 (用 LocalDate 专门存日期)
    private LocalTime startTime;// 开始时间 (用 LocalTime 专门存时间)
    private LocalTime endTime;  // 结束时间
    private String status;      // 状态
}