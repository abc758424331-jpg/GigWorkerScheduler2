package com.gigscheduler.backend.controller;

import com.alibaba.excel.EasyExcel;
import com.gigscheduler.backend.dto.ShiftDTO;
import com.gigscheduler.backend.dto.ShiftExcelDTO;
import com.gigscheduler.backend.mapper.ShiftMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/excel")
public class ExcelController {

    @Autowired
    private ShiftMapper shiftMapper;

    @GetMapping("/export")
    public void downloadExcel(HttpServletResponse response) throws IOException {
        List<ShiftDTO> databaseData = shiftMapper.findAllWithNames();
        List<ShiftExcelDTO> excelData = new ArrayList<>();

        for (ShiftDTO s : databaseData) {
            ShiftExcelDTO e = new ShiftExcelDTO();

            // 【修改核心】：在这里手动把时间转成 String，EasyExcel 就不会报错了
            if (s.getWorkDate() != null) {
                e.setWorkDate(s.getWorkDate().toString()); // 变成 "2026-02-14"
            }
            e.setRealName(s.getRealName());
            if (s.getStartTime() != null) {
                e.setStartTime(s.getStartTime().toString()); // 变成 "09:00"
            }
            if (s.getEndTime() != null) {
                e.setEndTime(s.getEndTime().toString()); // 变成 "12:00"
            }

            e.setStatus(s.getStatus());
            excelData.add(e);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("排班表", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), ShiftExcelDTO.class)
                .sheet("排班数据")
                .doWrite(excelData);
    }
}