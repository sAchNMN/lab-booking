package com.lab.javaee.controller;

import com.lab.common.api.BookingQuery;
import com.lab.common.api.PageResult;
import com.lab.common.api.Result;
import com.lab.common.dto.AuditDTO;
import com.lab.common.dto.BookingCreateDTO;
import com.lab.common.entity.ApprovalLog;
import com.lab.common.entity.Booking;
import com.lab.common.vo.OccupiedSlot;
import com.lab.javaee.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public Result<Void> create(@RequestBody BookingCreateDTO dto) {
        bookingService.create(dto);
        return Result.ok("预约申请已提交，等待管理员审批", null);
    }

    @GetMapping
    public Result<PageResult<Booking>> page(BookingQuery query) {
        return Result.ok(bookingService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Booking> detail(@PathVariable Long id) {
        return Result.ok(bookingService.detail(id));
    }

    @GetMapping("/{id}/logs")
    public Result<List<ApprovalLog>> logs(@PathVariable Long id) {
        return Result.ok(bookingService.logs(id));
    }

    /**
     * 预约前查询该设备已被占用的时段。
     * 放在 /occupied 而不是 /{id} 下，避免和路径变量混淆（Spring 优先匹配字面量路径）。
     */
    @GetMapping("/occupied")
    public Result<List<OccupiedSlot>> occupied(@RequestParam Long deviceId) {
        return Result.ok(bookingService.occupied(deviceId));
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody AuditDTO dto) {
        bookingService.audit(dto);
        return Result.ok(Boolean.TRUE.equals(dto.getApproved()) ? "已审批通过" : "已驳回", null);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        bookingService.cancel(id);
        return Result.ok("已取消预约", null);
    }

    @PutMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable Long id) {
        bookingService.finish(id);
        return Result.ok("已确认归还", null);
    }
}
