package com.studyroom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.studyroom.entity.Seat;
import com.studyroom.utils.Result;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SeatService extends IService<Seat> {

    /**
     * 获取所有座位
     */
    Result<List<Seat>> getAllSeats();

    /**
     * 获取座位平面图
     */
    Result<Map<String, Object>> getSeatMap();

    /**
     * 检查座位在指定时间段是否可用
     */
    Result<Boolean> checkSeatAvailability(Long seatId, LocalDateTime startTime, LocalDateTime endTime);
} 