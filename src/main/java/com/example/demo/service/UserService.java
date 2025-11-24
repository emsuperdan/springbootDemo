package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.dto.UserRegisterDTO;
import com.example.demo.entity.User;

public interface UserService extends IService<User> {
    User getByUsername(String username); // 根据用户名查询用户
    boolean register(UserRegisterDTO registerDTO); // 新增：用户注册
}