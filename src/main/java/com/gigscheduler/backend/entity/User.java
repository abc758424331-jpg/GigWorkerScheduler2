package com.gigscheduler.backend.entity;

import lombok.Data;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;

    // 角色: MANAGER(店长), WORKER(员工)
    private String role;

    // 时薪
    private Double hourlyRate;

    // 真实姓名
    private String realName;

    // 【新增】工作偏好
    // MORNING: 喜欢早班
    // NIGHT: 喜欢晚班
    // ANY: 随便
    private String preference;
}