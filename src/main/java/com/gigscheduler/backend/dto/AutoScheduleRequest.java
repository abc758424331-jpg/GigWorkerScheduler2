package com.gigscheduler.backend.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AutoScheduleRequest {

    // 目标日期 (例如: 2026-02-15)
    private LocalDate targetDate;

    // 上班时间
    private LocalTime startTime;

    // 下班时间
    private LocalTime endTime;

    // 需要几个人？
    private Integer needCount;
}