package com.studyroom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.studyroom.dto.ReservationDto;
import com.studyroom.entity.Reservation;
import com.studyroom.utils.Result;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReservationService extends IService<Reservation> {

    /**
     * 创建预约
     */
    Result<Void> createReservation(ReservationDto reservationDto, Long userId);

    /**
     * 取消预约
     */
    Result<Void> cancelReservation(Long reservationId, Long userId);

    /**
     * 获取用户的预约记录
     */
    Result<List<Reservation>> getUserReservations(Long userId);

    /**
     * 获取所有预约记录（管理员用）
     */
    Result<List<Reservation>> getAllReservations();

    /**
     * 获取指定日期的座位预约情况
     */
    Result<Map<Long, List<Map<String, Object>>>> getSeatReservationsByDate(LocalDate date);
} 