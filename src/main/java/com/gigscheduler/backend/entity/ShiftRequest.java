package com.gigscheduler.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShiftRequest {
    private Integer id;

    // 哪个班次要被转让
    private Integer shiftId;

    // 谁发起的申请 (原班主)
    private Integer fromUserId;

    // 谁接单了 (新班主，如果还没人接就是 null)
    private Integer toUserId;

    // 换班理由
    private String reason;

    // 状态: 'PENDING'(待接单), 'APPROVED'(已成交)
    private String status;

    // 申请时间
    private LocalDateTime createTime;
}