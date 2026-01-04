package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stats") // 这个控制器专门处理 /stats 开头的请求
public class StatsController {

    @Autowired
    private UserMapper userMapper;

    // 接口地址: http://localhost:8080/stats/pie
    // 作用：返回给前端画饼图用的数据
    @GetMapping("/pie")
    public List<Map<String, Object>> getPieChartData() {
        return userMapper.countUserByRole();
    }
}