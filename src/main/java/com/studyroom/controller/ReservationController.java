package com.studyroom.controller;

import com.studyroom.dto.ReservationDto;
import com.studyroom.entity.Reservation;
import com.studyroom.service.ReservationService;
import com.studyroom.utils.Result;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Resource
    private ReservationService reservationService;

    /**
     * 创建预约
     */
    @PostMapping("/create")
    public Result<Void> createReservation(@RequestBody @Valid ReservationDto reservationDto, HttpServletRequest request) {
        // 安全获取userId
        Long userId = getUserIdFromRequest(request);
        return reservationService.createReservation(reservationDto, userId);
    }

    /**
     * 取消预约
     */
    @PutMapping("/cancel/{id}")
    public Result<Void> cancelReservation(@PathVariable Long id, HttpServletRequest request) {
        // 安全获取userId
        Long userId = getUserIdFromRequest(request);
        return reservationService.cancelReservation(id, userId);
    }

    /**
     * 获取用户的预约记录
     */
    @GetMapping("/user")
    public Result<List<Reservation>> getUserReservations(HttpServletRequest request) {
        // 安全获取userId
        Long userId = getUserIdFromRequest(request);
        return reservationService.getUserReservations(userId);
    }

    /**
     * 获取指定日期的座位预约情况
     */
    @GetMapping("/date")
    public Result<Map<Long, List<Map<String, Object>>>> getSeatReservationsByDate(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return reservationService.getSeatReservationsByDate(date);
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