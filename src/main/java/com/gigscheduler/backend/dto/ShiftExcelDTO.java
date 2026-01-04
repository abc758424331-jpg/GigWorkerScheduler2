package com.gigscheduler.backend.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
@ColumnWidth(20)
public class ShiftExcelDTO {

    // 【修改】把类型改成 String (字符串)，防止转换报错
    @ExcelProperty("排班日期")
    private String workDate;

    @ExcelProperty("员工姓名")
    private String realName;

    // 【修改】把类型改成 String
    @ExcelProperty("开始时间")
    private String startTime;

    // 【修改】把类型改成 String
    @ExcelProperty("结束时间")
    private String endTime;

    @ExcelProperty("状态")
    private String status;
}