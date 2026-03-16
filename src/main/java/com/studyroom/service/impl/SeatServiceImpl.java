package com.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studyroom.entity.Reservation;
import com.studyroom.entity.Seat;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.mapper.SeatMapper;
import com.studyroom.service.SeatService;
import com.studyroom.utils.Result;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SeatServiceImpl extends ServiceImpl<SeatMapper, Seat> implements SeatService {

    @Resource
    private ReservationMapper reservationMapper;

    @Override
    public Result<List<Seat>> getAllSeats() {
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Seat::getIsDeleted, 0);
        List<Seat> seats = this.list(queryWrapper);
        return Result.success(seats);
    }

    @Override
    public Result<Map<String, Object>> getSeatMap() {
        // 获取所有座位
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Seat::getIsDeleted, 0);
        queryWrapper.orderByAsc(Seat::getRowNum).orderByAsc(Seat::getColNum);
        List<Seat> seats = this.list(queryWrapper);

        // 计算最大行数和列数
        int maxRow = 0;
        int maxCol = 0;
        for (Seat seat : seats) {
            maxRow = Math.max(maxRow, seat.getRowNum());
            maxCol = Math.max(maxCol, seat.getColNum());
        }

        // 构建座位平面图
        List<List<Map<String, Object>>> seatMap = new ArrayList<>();
        for (int i = 0; i <= maxRow; i++) {
            List<Map<String, Object>> row = new ArrayList<>();
            for (int j = 0; j <= maxCol; j++) {
                Map<String, Object> cell = new HashMap<>();
                cell.put("type", "empty"); // 默认为空
                cell.put("seatId", null);
                cell.put("seatCode", "");
                cell.put("status", null);
                row.add(cell);
            }
            seatMap.add(row);
        }

        // 填充座位信息
        for (Seat seat : seats) {
            Map<String, Object> cell = seatMap.get(seat.getRowNum()).get(seat.getColNum());
            cell.put("type", "seat");
            cell.put("seatId", seat.getId());
            cell.put("seatCode", seat.getSeatCode());
            cell.put("status", seat.getStatus());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("seatMap", seatMap);
        result.put("maxRow", maxRow);
        result.put("maxCol", maxCol);

        return Result.success(result);
    }

    @Override
    public Result<Boolean> checkSeatAvailability(Long seatId, LocalDateTime startTime, LocalDateTime endTime) {
        if (seatId == null || startTime == null || endTime == null) {
            return Result.error("参数不完整");
        }

        // 检查座位是否存在
        Seat seat = this.getById(seatId);
        if (seat == null || seat.getIsDeleted() == 1) {
            return Result.error("座位不存在");
        }

        // 检查座位是否可用
        if (seat.getStatus() != 0) {
            return Result.error("座位不可用");
        }

        // 检查时间是否合理
        if (startTime.isAfter(endTime) || startTime.isBefore(LocalDateTime.now())) {
            return Result.error("预约时间不合理");
        }

        // 检查预约时长是否至少2小时
        if (endTime.minusHours(2).isBefore(startTime)) {
            return Result.error("预约时长必须至少2小时");
        }

        // 检查座位在指定时间段是否已被预约
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getSeatId, seatId);
        queryWrapper.eq(Reservation::getIsDeleted, 0);
        queryWrapper.eq(Reservation::getStatus, 0); // 只检查状态为预约中的记录
        
        // 检查是否与现有预约时间冲突
        queryWrapper.and(wrapper -> 
            wrapper.and(w -> 
                w.le(Reservation::getStartTime, startTime)
                .ge(Reservation::getEndTime, startTime)
            ).or(w -> 
                w.le(Reservation::getStartTime, endTime)
                .ge(Reservation::getEndTime, endTime)
            ).or(w -> 
                w.ge(Reservation::getStartTime, startTime)
                .le(Reservation::getEndTime, endTime)
            )
        );
        
        long count = reservationMapper.selectCount(queryWrapper);
        
        return Result.success(count == 0);
    }
} 