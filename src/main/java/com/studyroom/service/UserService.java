package com.studyroom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.studyroom.dto.LoginDto;
import com.studyroom.dto.RegisterDto;
import com.studyroom.entity.User;
import com.studyroom.utils.Result;

public interface UserService extends IService<User> {

    /**
     * 用户登录
     */
    Result<String> login(LoginDto loginDto);

    /**
     * 用户注册
     */
    Result<Void> register(RegisterDto registerDto);

    /**
     * 获取当前用户信息
     */
    Result<User> getUserInfo(Long userId);

    /**
     * 更新用户信息
     */
    Result<Void> updateUserInfo(User user);
} 