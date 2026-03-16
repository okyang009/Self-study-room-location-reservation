package com.studyroom.controller;

import com.studyroom.entity.Seat;
import com.studyroom.service.SeatService;
import com.studyroom.utils.Result;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seat")
public class SeatController {

    @Resource
    private SeatService seatService;

    /**
     * 获取所有座位
     */
    @GetMapping("/list")
    public Result<List<Seat>> getAllSeats() {
        return seatService.getAllSeats();
    }

    /**
     * 获取座位平面图
     */
    @GetMapping("/map")
    public Result<Map<String, Object>> getSeatMap() {
        return seatService.getSeatMap();
    }

    /**
     * 检查座位在指定时间段是否可用
     */
    @GetMapping("/check")
    public Result<Boolean> checkSeatAvailability(
            @RequestParam Long seatId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return seatService.checkSeatAvailability(seatId, startTime, endTime);
    }
}