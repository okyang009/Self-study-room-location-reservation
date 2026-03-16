package com.studyroom.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studyroom.dto.LoginDto;
import com.studyroom.entity.Reservation;
import com.studyroom.entity.Seat;
import com.studyroom.entity.User;
import com.studyroom.service.ReservationService;
import com.studyroom.service.SeatService;
import com.studyroom.service.UserService;
import com.studyroom.utils.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private UserService userService;

    @Resource
    private SeatService seatService;

    @Resource
    private ReservationService reservationService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody @Valid LoginDto loginDto) {
        Result<String> result = userService.login(loginDto);
        if (result.getCode() == 200) {
            // 验证是否是管理员
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, loginDto.getUsername());
            User user = userService.getOne(queryWrapper);
            if (user != null && user.getRole() != 1) {
                return Result.error("非管理员账号，无法登录");
            }
        }
        return result;
    }

    /**
     * 获取所有用户
     */
    @GetMapping("/users")
    public Result<List<User>> getAllUsers(HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getIsDeleted, 0);
        queryWrapper.orderByDesc(User::getCreateTime);
        List<User> users = userService.list(queryWrapper);
        // 出于安全考虑，不返回密码
        users.forEach(user -> user.setPassword(null));
        return Result.success(users);
    }

    /**
     * 添加用户
     */
    @PostMapping("/user")
    public Result<Void> addUser(@RequestBody User user, HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, user.getUsername());
        queryWrapper.eq(User::getIsDeleted, 0);
        long count = userService.count(queryWrapper);
        if (count > 0) {
            return Result.error("用户名已存在");
        }

        // 设置创建时间和更新时间
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setIsDeleted(0);

        // 保存用户
        boolean success = userService.save(user);
        if (!success) {
            return Result.error("添加用户失败");
        }

        return Result.success();
    }

    /**
     * 更新用户
     */
    @PutMapping("/user/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user, HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        User existingUser = userService.getById(id);
        if (existingUser == null) {
            return Result.error("用户不存在");
        }

        // 设置更新时间和ID
        user.setId(id);
        user.setUpdateTime(LocalDateTime.now());
        // 不允许修改用户名和删除状态
        user.setUsername(existingUser.getUsername());
        user.setIsDeleted(existingUser.getIsDeleted());

        boolean success = userService.updateById(user);
        if (!success) {
            return Result.error("更新用户失败");
        }

        return Result.success();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/{id}")
    public Result<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        User existingUser = userService.getById(id);
        if (existingUser == null) {
            return Result.error("用户不存在");
        }

        // 逻辑删除
        existingUser.setIsDeleted(1);
        existingUser.setUpdateTime(LocalDateTime.now());

        boolean success = userService.updateById(existingUser);
        if (!success) {
            return Result.error("删除用户失败");
        }

        return Result.success();
    }

    /**
     * 获取所有座位
     */
    @GetMapping("/seats")
    public Result<List<Seat>> getAllSeats(HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        return seatService.getAllSeats();
    }

    /**
     * 添加座位
     */
    @PostMapping("/seat")
    public Result<Void> addSeat(@RequestBody Seat seat, HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        // 检查座位编号是否已存在
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Seat::getSeatCode, seat.getSeatCode());
        queryWrapper.eq(Seat::getIsDeleted, 0);
        long count = seatService.count(queryWrapper);
        if (count > 0) {
            return Result.error("座位编号已存在");
        }

        // 默认可用
        if (seat.getStatus() == null) {
            seat.setStatus(0);
        }
        seat.setIsDeleted(0);

        boolean success = seatService.save(seat);
        if (!success) {
            return Result.error("添加座位失败");
        }

        return Result.success();
    }

    /**
     * 更新座位
     */
    @PutMapping("/seat/{id}")
    public Result<Void> updateSeat(@PathVariable Long id, @RequestBody Seat seat, HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        Seat existingSeat = seatService.getById(id);
        if (existingSeat == null) {
            return Result.error("座位不存在");
        }

        // 设置ID和删除状态
        seat.setId(id);
        seat.setIsDeleted(existingSeat.getIsDeleted());

        boolean success = seatService.updateById(seat);
        if (!success) {
            return Result.error("更新座位失败");
        }

        return Result.success();
    }

    /**
     * 删除座位
     */
    @DeleteMapping("/seat/{id}")
    public Result<Void> deleteSeat(@PathVariable Long id, HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        Seat existingSeat = seatService.getById(id);
        if (existingSeat == null) {
            return Result.error("座位不存在");
        }

        // 逻辑删除
        boolean update = seatService.lambdaUpdate().set(Seat::getIsDeleted, 1).eq(Seat::getId, id).update();
        if (!update) {
            return Result.error("删除座位失败");
        }

        return Result.success();
    }

    /**
     * 获取所有预约记录
     */
    @GetMapping("/reservations")
    public Result<List<Reservation>> getAllReservations(HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        return reservationService.getAllReservations();
    }

    /**
     * 取消预约
     */
    @PutMapping("/reservation/cancel/{id}")
    public Result<Void> cancelReservation(@PathVariable Long id, HttpServletRequest request) {
        // 验证是否是管理员
        Integer role = (Integer) request.getAttribute("role");
        if (role != 1) {
            return Result.error(403, "权限不足");
        }

        Long userId = getUserIdFromRequest(request);
        return reservationService.cancelReservation(id, userId);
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