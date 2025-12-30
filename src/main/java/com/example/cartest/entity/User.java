package com.example.cartest.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String role; // admin/user
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}