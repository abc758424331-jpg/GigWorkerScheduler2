package com.gigscheduler.backend.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class ScheduleConfirmRequest {

    // 目标日期
    private LocalDate targetDate;

    // 【关键】这里改成了 items 列表，而不是原来的 userIds
    private List<ConfirmItem> items;

    // 内部类：定义清单里每一行的结构（谁？几点来？几点走？）
    @Data
    public static class ConfirmItem {
        private Integer userId;
        private LocalTime startTime;
        private LocalTime endTime;
    }
}