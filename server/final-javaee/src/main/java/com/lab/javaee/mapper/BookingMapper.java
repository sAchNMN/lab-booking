package com.lab.javaee.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lab.common.api.BookingQuery;
import com.lab.common.entity.Booking;
import com.lab.common.vo.NameValue;
import com.lab.common.vo.OccupiedSlot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BookingMapper extends BaseMapper<Booking> {

    /** 预约单分页（联表带出设备名、申请人姓名） */
    IPage<Booking> selectBookingPage(IPage<Booking> page, @Param("q") BookingQuery query);

    /**
     * 统计某设备在指定时段内的冲突数量。
     * 重叠判定条件：existing.start < new.end AND existing.end > new.start
     */
    int countOverlap(@Param("deviceId") Long deviceId,
                     @Param("startTime") LocalDateTime startTime,
                     @Param("endTime") LocalDateTime endTime,
                     @Param("excludeId") Long excludeId);

    List<NameValue> statusStats();

    List<NameValue> deviceRank();

    long countToday(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /** 某设备尚未结束的占用时段，供预约弹窗提前提示 */
    List<OccupiedSlot> selectOccupied(@Param("deviceId") Long deviceId, @Param("from") LocalDateTime from);
}
