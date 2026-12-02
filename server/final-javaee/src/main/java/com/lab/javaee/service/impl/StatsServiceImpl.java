package com.lab.javaee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.common.constant.BookingStatus;
import com.lab.common.entity.Booking;
import com.lab.common.vo.StatsVO;
import com.lab.javaee.mapper.BookingMapper;
import com.lab.javaee.mapper.DeviceMapper;
import com.lab.javaee.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final DeviceMapper deviceMapper;
    private final BookingMapper bookingMapper;

    @Override
    public StatsVO overview() {
        StatsVO vo = new StatsVO();
        vo.setDeviceTotal(deviceMapper.selectCount(null));
        vo.setBookingTotal(bookingMapper.selectCount(null));
        vo.setPendingTotal(bookingMapper.selectCount(new LambdaQueryWrapper<Booking>()
                .eq(Booking::getStatus, BookingStatus.PENDING)));

        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        vo.setTodayBooking(bookingMapper.countToday(dayStart, dayStart.plusDays(1)));

        vo.setStatusStats(bookingMapper.statusStats());
        vo.setDeviceRank(bookingMapper.deviceRank());
        return vo;
    }
}
