package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.dto.AutoScheduleRequest;
import com.gigscheduler.backend.dto.ScheduleConfirmRequest;
import com.gigscheduler.backend.service.AutoScheduleService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/schedule")
public class AutoScheduleController {

    @Autowired
    private AutoScheduleService autoScheduleService;

    // 1. 预览接口 (对应 Service 的 previewSchedule)
    @PostMapping("/preview")
    public List<Map<String, Object>> preview(@RequestBody AutoScheduleRequest request, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (!"MANAGER".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有店长可以使用自动排班");
        }
        if (request.getStartTime() == null || request.getEndTime() == null || !request.getStartTime().isBefore(request.getEndTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "开始时间必须早于结束时间");
        }
        return autoScheduleService.previewSchedule(request);
    }

    // 2. 确认接口 (对应 Service 的 confirmSchedule)
    // 注意：这里接收的是包含 items 清单的新版请求
    @PostMapping("/confirm")
    public String confirm(@RequestBody ScheduleConfirmRequest request, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (!"MANAGER".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有店长可以发布排班");
        }
        if (request.getItems() != null) {
            for (ScheduleConfirmRequest.ConfirmItem item : request.getItems()) {
                if (item.getStartTime() == null || item.getEndTime() == null || !item.getStartTime().isBefore(item.getEndTime())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "开始时间必须早于结束时间");
                }
            }
        }
        autoScheduleService.confirmSchedule(request);
        return "✅ 排班已根据您的调整发布！";
    }
}
