package com.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studyroom.dto.ReservationDto;
import com.studyroom.entity.Reservation;
import com.studyroom.entity.Seat;
import com.studyroom.entity.User;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.service.ReservationService;
import com.studyroom.service.SeatService;
import com.studyroom.service.UserService;
import com.studyroom.utils.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Resource
    private SeatService seatService;

    @Resource
    private UserService userService;

    @Override
    @Transactional
    public Result<Void> createReservation(ReservationDto reservationDto, Long userId) {
        if (reservationDto == null || userId == null) {
            return Result.error("参数不完整");
        }

        // 检查用户是否存在
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 检查用户角色，管理员不能预约
        if (user.getRole() == 1) {
            return Result.error("管理员不能预约座位");
        }

        // 检查座位是否存在
        Seat seat = seatService.getById(reservationDto.getSeatId());
        if (seat == null || seat.getIsDeleted() == 1) {
            return Result.error("座位不存在");
        }

        // 检查座位是否可用
        if (seat.getStatus() != 0) {
            return Result.error("座位不可用");
        }

        // 检查时间是否合理
        LocalDateTime startTime = reservationDto.getStartTime();
        LocalDateTime endTime = reservationDto.getEndTime();
        
        if (startTime == null || endTime == null) {
            return Result.error("预约时间不能为空");
        }
        
        if (startTime.isAfter(endTime) || startTime.isBefore(LocalDateTime.now())) {
            return Result.error("预约时间不合理");
        }

        // 检查预约时长是否至少2小时
        if (endTime.minusHours(2).isBefore(startTime)) {
            return Result.error("预约时长必须至少2小时");
        }

        // 检查座位在指定时间段是否已被预约
        Result<Boolean> availabilityResult = seatService.checkSeatAvailability(
                reservationDto.getSeatId(), startTime, endTime);
        
        if (availabilityResult.getCode() != 200 || !availabilityResult.getData()) {
            return Result.error("座位在该时间段已被预约");
        }

        // 创建预约记录
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setSeatId(reservationDto.getSeatId());
        reservation.setSeatCode(seat.getSeatCode());
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setStatus(0); // 预约中
        reservation.setCreateTime(LocalDateTime.now());
        reservation.setUpdateTime(LocalDateTime.now());
        reservation.setIsDeleted(0);
        
        boolean success = this.save(reservation);
        if (!success) {
            return Result.error("预约失败");
        }
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> cancelReservation(Long reservationId, Long userId) {
        if (reservationId == null || userId == null) {
            return Result.error("参数不完整");
        }

        // 查询预约记录
        Reservation reservation = this.getById(reservationId);
        if (reservation == null || reservation.getIsDeleted() == 1) {
            return Result.error("预约记录不存在");
        }

        // 检查是否已完成或已取消
        if (reservation.getStatus() != 0) {
            return Result.error("该预约已完成或已取消，无法取消");
        }

        // 检查是否是当前用户的预约
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 管理员可以取消任何人的预约，普通用户只能取消自己的预约
        if (user.getRole() != 1 && !reservation.getUserId().equals(userId)) {
            return Result.error("您无权取消他人的预约");
        }

        // 更新预约状态
        reservation.setStatus(2); // 已取消
        reservation.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(reservation);
        if (!success) {
            return Result.error("取消预约失败");
        }
        
        return Result.success();
    }

    @Override
    public Result<List<Reservation>> getUserReservations(Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }

        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getUserId, userId);
        queryWrapper.eq(Reservation::getIsDeleted, 0);
        queryWrapper.orderByDesc(Reservation::getCreateTime);
        
        List<Reservation> reservations = this.list(queryWrapper);
        
        return Result.success(reservations);
    }

    @Override
    public Result<List<Reservation>> getAllReservations() {
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getIsDeleted, 0);
        queryWrapper.orderByDesc(Reservation::getCreateTime);
        
        List<Reservation> reservations = this.list(queryWrapper);
        
        return Result.success(reservations);
    }

    @Override
    public Result<Map<Long, List<Map<String, Object>>>> getSeatReservationsByDate(LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }

        // 获取指定日期的开始和结束时间
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        // 查询当天的所有预约
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getIsDeleted, 0);
        queryWrapper.eq(Reservation::getStatus, 0); // 只查询状态为预约中的记录
        
        // 查询与当天有交集的预约
        queryWrapper.and(wrapper ->
            wrapper.and(w ->
                w.le(Reservation::getStartTime, startOfDay)
                .ge(Reservation::getEndTime, startOfDay)
            ).or(w ->
                w.le(Reservation::getStartTime, endOfDay)
                .ge(Reservation::getEndTime, endOfDay)
            ).or(w ->
                w.ge(Reservation::getStartTime, startOfDay)
                .le(Reservation::getEndTime, endOfDay)
            )
        );
        
        List<Reservation> reservations = this.list(queryWrapper);
        
        // 按座位ID分组
        Map<Long, List<Map<String, Object>>> result = new HashMap<>();
        
        for (Reservation reservation : reservations) {
            Long seatId = reservation.getSeatId();
            
            if (!result.containsKey(seatId)) {
                result.put(seatId, new ArrayList<>());
            }
            
            Map<String, Object> timeSlot = new HashMap<>();
            timeSlot.put("reservationId", reservation.getId());
            timeSlot.put("userId", reservation.getUserId());
            timeSlot.put("startTime", reservation.getStartTime());
            timeSlot.put("endTime", reservation.getEndTime());
            
            result.get(seatId).add(timeSlot);
        }
        
        return Result.success(result);
    }
} 