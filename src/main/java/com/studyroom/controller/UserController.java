package com.studyroom.controller;

import com.studyroom.dto.LoginDto;
import com.studyroom.dto.RegisterDto;
import com.studyroom.entity.User;
import com.studyroom.service.UserService;
import com.studyroom.utils.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody @Valid LoginDto loginDto) {
        return userService.login(loginDto);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterDto registerDto) {
        return userService.register(registerDto);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        return userService.getUserInfo(userId);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        user.setId(userId); // 确保只能修改自己的信息
        return userService.updateUserInfo(user);
    }
    
    /**
     * 从请求中安全获取userId
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj == null) {
            return null;
        }
        if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        }
        return Long.valueOf(userIdObj.toString());
    }
} 