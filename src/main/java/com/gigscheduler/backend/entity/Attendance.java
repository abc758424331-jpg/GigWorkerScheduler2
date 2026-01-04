package com.gigscheduler.backend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class Attendance {
    private Integer id;
    private Integer userId;
    private LocalDate workDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal duration; // 时长
    private BigDecimal earnings; // 赚了多少钱
}