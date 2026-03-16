package com.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studyroom.dto.LoginDto;
import com.studyroom.dto.RegisterDto;
import com.studyroom.entity.User;
import com.studyroom.mapper.UserMapper;
import com.studyroom.service.UserService;
import com.studyroom.utils.JwtUtils;
import com.studyroom.utils.Result;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public Result<String> login(LoginDto loginDto) {
        // 参数校验
        if (loginDto == null || !StringUtils.hasText(loginDto.getUsername()) || !StringUtils.hasText(loginDto.getPassword())) {
            return Result.error("用户名或密码不能为空");
        }

        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, loginDto.getUsername());
        queryWrapper.eq(User::getIsDeleted, 0);
        User user = this.getOne(queryWrapper);

        // 验证用户是否存在
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 验证密码
        if (!user.getPassword().equals(loginDto.getPassword())) {
            return Result.error("密码错误");
        }

        // 生成token
        String token = JwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        return Result.success(token);
    }

    @Override
    public Result<Void> register(RegisterDto registerDto) {
        // 参数校验
        if (registerDto == null) {
            return Result.error("注册信息不能为空");
        }

        if (!StringUtils.hasText(registerDto.getUsername()) || !StringUtils.hasText(registerDto.getPassword())) {
            return Result.error("用户名或密码不能为空");
        }

        if (!registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            return Result.error("两次输入的密码不一致");
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, registerDto.getUsername());
        queryWrapper.eq(User::getIsDeleted, 0);
        long count = this.count(queryWrapper);
        if (count > 0) {
            return Result.error("用户名已存在");
        }

        // 创建用户
        User user = new User();
        user.setUsername(registerDto.getUsername());
        user.setPassword(registerDto.getPassword());
        user.setName(registerDto.getName());
        user.setEmail(registerDto.getEmail());
        user.setPhone(registerDto.getPhone());
        user.setRole(0); // 默认为普通用户
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setIsDeleted(0);

        // 保存用户
        boolean success = this.save(user);
        if (!success) {
            return Result.error("注册失败");
        }

        return Result.success();
    }

    @Override
    public Result<User> getUserInfo(Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }

        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 出于安全考虑，不返回密码
        user.setPassword(null);

        return Result.success(user);
    }

    @Override
    public Result<Void> updateUserInfo(User user) {
        if (user == null || user.getId() == null) {
            return Result.error("用户信息不完整");
        }

        User existingUser = this.getById(user.getId());
        if (existingUser == null) {
            return Result.error("用户不存在");
        }

        // 更新用户信息
        user.setUpdateTime(LocalDateTime.now());
        // 不允许修改用户名、角色和删除状态
        user.setUsername(existingUser.getUsername());
        user.setRole(existingUser.getRole());
        user.setIsDeleted(existingUser.getIsDeleted());
        
        boolean success = this.updateById(user);
        if (!success) {
            return Result.error("更新失败");
        }

        return Result.success();
    }
} 