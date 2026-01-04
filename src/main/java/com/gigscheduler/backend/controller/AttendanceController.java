package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.entity.User;
import com.gigscheduler.backend.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private UserMapper userMapper;

    // 模拟打卡上班
    // 网址: http://localhost:8080/attendance/clockIn?userId=1
    @GetMapping("/clockIn")
    public String clockIn(@RequestParam("userId") Integer userId) {
        // 1. 先检查人存不存在 (调用刚才 UserMapper 里修复的 findById 方法)
        User user = userMapper.findById(userId);
        if (user == null) {
            return "❌ 打卡失败：用户不存在！";
        }

        // 2. 简单的打卡逻辑 (为了演示 MVP，暂时直接返回成功)
        return "✅ " + user.getRealName() + " 上班打卡成功！时间：" + LocalDateTime.now();
    }

    // 模拟打卡下班
    @GetMapping("/clockOut")
    public String clockOut(@RequestParam("userId") Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return "❌ 用户不存在";
        }
        return "👋 " + user.getRealName() + " 下班打卡成功！";
    }
}