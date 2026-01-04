package com.gigscheduler.backend.dto;

import com.gigscheduler.backend.entity.Shift;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true) // 让它继承父类的属性
public class ShiftDTO extends Shift {
    // ShiftDTO 继承了 Shift 的所有属性 (id, date, start...)
    // 我们只需要额外加一个属性：

    private String realName; // 员工的真实姓名
}