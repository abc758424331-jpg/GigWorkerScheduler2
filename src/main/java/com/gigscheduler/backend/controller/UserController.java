package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.entity.User;
import com.gigscheduler.backend.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user") // 所有跟用户有关的请求都以 /user 开头
public class UserController {

    @Autowired // 自动把刚才写的 Mapper 注入进来
    private UserMapper userMapper;

    // 1. 查询所有用户 (浏览器输入: localhost:8080/user/list)
    @GetMapping("/list")
    public List<User> listUsers() {
        return userMapper.findAll();
    }

    // 2. 新增一个员工 (用来测试插入功能)
    @GetMapping("/add")
    public String addWorker() {
        User u = new User();
        u.setUsername("zhangsan");
        u.setPassword("123456");
        u.setRole("WORKER");
        userMapper.insert(u);
        return "员工张三添加成功！";
    }
}