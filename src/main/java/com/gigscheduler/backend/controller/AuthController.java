package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.entity.User;
import com.gigscheduler.backend.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> req, HttpSession session) {
        String username = req.get("username");
        String password = req.get("password");
        if (username == null || password == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少用户名或密码");
        }
        User u = userMapper.findByUsername(username);
        if (u == null || u.getPassword() == null || !u.getPassword().equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        session.setAttribute("userId", u.getId());
        session.setAttribute("role", u.getRole());
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", u.getId());
        resp.put("username", u.getUsername());
        resp.put("realName", u.getRealName());
        resp.put("role", u.getRole());
        return resp;
    }

    @PostMapping("/loginForm")
    public Map<String, Object> loginForm(@RequestParam String username,
                                         @RequestParam String password,
                                         HttpSession session) {
        User u = userMapper.findByUsername(username);
        if (u == null || u.getPassword() == null || !u.getPassword().equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        session.setAttribute("userId", u.getId());
        session.setAttribute("role", u.getRole());
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", u.getId());
        resp.put("username", u.getUsername());
        resp.put("realName", u.getRealName());
        resp.put("role", u.getRole());
        return resp;
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Integer id = (Integer) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录");
        }
        User u = userMapper.findById(id);
        if (u == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录");
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", u.getId());
        resp.put("username", u.getUsername());
        resp.put("realName", u.getRealName());
        resp.put("role", u.getRole());
        return resp;
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "已退出登录";
    }
}
