package com.lab.javaee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.api.BookingQuery;
import com.lab.common.api.PageResult;
import com.lab.common.constant.BookingStatus;
import com.lab.common.constant.DeviceStatus;
import com.lab.common.dto.AuditDTO;
import com.lab.common.dto.BookingCreateDTO;
import com.lab.common.entity.ApprovalLog;
import com.lab.common.entity.Booking;
import com.lab.common.entity.Device;
import com.lab.common.entity.User;
import com.lab.common.exception.BusinessException;
import com.lab.common.vo.OccupiedSlot;
import com.lab.javaee.mapper.ApprovalLogMapper;
import com.lab.javaee.mapper.BookingMapper;
import com.lab.javaee.mapper.DeviceMapper;
import com.lab.javaee.mapper.UserMapper;
import com.lab.javaee.security.UserContext;
import com.lab.javaee.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约核心业务。
 * <p>
 * 这里集中了三个答辩高频考点：
 * 1) 时段冲突检测（区间重叠判定）；
 * 2) 乐观锁防止重复审批；
 * 3) @Transactional 保证主表与流水表的一致性。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingMapper bookingMapper;
    private final DeviceMapper deviceMapper;
    private final UserMapper userMapper;
    private final ApprovalLogMapper approvalLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BookingCreateDTO dto) {
        Long userId = UserContext.userId();

        // ---------- 1. 参数校验 ----------
        if (dto.getDeviceId() == null) {
            throw new BusinessException("请选择要预约的设备");
        }
        LocalDateTime start = dto.getStartTime();
        LocalDateTime end = dto.getEndTime();
        if (start == null || end == null) {
            throw new BusinessException("请选择预约的开始和结束时间");
        }
        if (!start.isBefore(end)) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (start.isBefore(LocalDateTime.now())) {
            throw new BusinessException("不能预约已经过去的时间段");
        }

        // ---------- 2. 设备状态校验 ----------
        Device device = deviceMapper.selectById(dto.getDeviceId());
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        if (device.getStatus() == null || device.getStatus() != DeviceStatus.AVAILABLE) {
            throw new BusinessException("该设备当前状态为「"
                    + DeviceStatus.desc(device.getStatus()) + "」，暂不可预约");
        }

        // ---------- 3. 时段冲突检测 ----------
        // 重叠判定：已有预约.start < 新预约.end 且 已有预约.end > 新预约.start
        int overlap = bookingMapper.countOverlap(dto.getDeviceId(), start, end, null);
        if (overlap > 0) {
            throw new BusinessException("该设备在所选时段已有 " + overlap + " 条预约，请更换时间");
        }

        // ---------- 4. 落库 ----------
        Booking booking = new Booking();
        booking.setDeviceId(dto.getDeviceId());
        booking.setUserId(userId);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setPurpose(dto.getPurpose());
        booking.setStatus(BookingStatus.PENDING);
        booking.setVersion(0);
        booking.setCreateTime(LocalDateTime.now());
        booking.setUpdateTime(LocalDateTime.now());
        bookingMapper.insert(booking);

        // ---------- 5. 写审批流水 ----------
        writeLog(booking.getId(), userId, "SUBMIT", "提交预约申请：" + device.getName());
        log.info("用户 {} 提交预约，设备 {}，时段 {} ~ {}", userId, device.getName(), start, end);
    }

    @Override
    public PageResult<Booking> page(BookingQuery query) {
        // 学生只能看自己的预约；管理员不限制
        if (!UserContext.isAdmin()) {
            query.setUserId(UserContext.userId());
        }
        Page<Booking> page = new Page<>(query.safePageNum(), query.safePageSize());
        IPage<Booking> result = bookingMapper.selectBookingPage(page, query);
        result.getRecords().forEach(b -> b.setStatusText(BookingStatus.desc(b.getStatus())));
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public Booking detail(Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预约单不存在");
        }
        if (!UserContext.isAdmin() && !booking.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(403, "无权查看他人的预约单");
        }
        booking.setStatusText(BookingStatus.desc(booking.getStatus()));
        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(AuditDTO dto) {
        requireAdmin();
        if (dto.getBookingId() == null) {
            throw new BusinessException("缺少预约单 id");
        }
        if (dto.getApproved() == null) {
            throw new BusinessException("请选择通过或驳回");
        }

        Booking booking = bookingMapper.selectById(dto.getBookingId());
        if (booking == null) {
            throw new BusinessException("预约单不存在");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("该预约单已被处理，当前状态：" + BookingStatus.desc(booking.getStatus()));
        }

        Booking update = new Booking();
        update.setId(booking.getId());
        // 关键：带上查询时读到的版本号，交给乐观锁插件拼接 WHERE version = ?
        update.setVersion(booking.getVersion());
        update.setStatus(dto.getApproved() ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        update.setAuditRemark(dto.getRemark());
        update.setUpdateTime(LocalDateTime.now());

        int rows = bookingMapper.updateById(update);
        if (rows == 0) {
            // 并发场景：两个管理员同时点了通过
            throw new BusinessException("该预约单已被其他管理员处理，请刷新后重试");
        }

        writeLog(booking.getId(), UserContext.userId(),
                dto.getApproved() ? "APPROVE" : "REJECT",
                dto.getRemark() == null ? (dto.getApproved() ? "审批通过" : "审批驳回") : dto.getRemark());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预约单不存在");
        }
        if (!booking.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(403, "只能取消自己的预约");
        }
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.APPROVED) {
            throw new BusinessException("当前状态「" + BookingStatus.desc(booking.getStatus()) + "」不可取消");
        }

        Booking update = new Booking();
        update.setId(booking.getId());
        update.setVersion(booking.getVersion());
        update.setStatus(BookingStatus.CANCELED);
        update.setUpdateTime(LocalDateTime.now());
        int rows = bookingMapper.updateById(update);
        if (rows == 0) {
            throw new BusinessException("预约单状态已变化，请刷新后重试");
        }
        writeLog(booking.getId(), UserContext.userId(), "CANCEL", "用户取消预约");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long id) {
        requireAdmin();
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预约单不存在");
        }
        if (booking.getStatus() != BookingStatus.APPROVED) {
            throw new BusinessException("只有「已通过」的预约单才能确认归还");
        }

        Booking update = new Booking();
        update.setId(booking.getId());
        update.setVersion(booking.getVersion());
        update.setStatus(BookingStatus.FINISHED);
        update.setUpdateTime(LocalDateTime.now());
        int rows = bookingMapper.updateById(update);
        if (rows == 0) {
            throw new BusinessException("预约单状态已变化，请刷新后重试");
        }
        writeLog(booking.getId(), UserContext.userId(), "FINISH", "设备已归还，流程结束");
    }

    @Override
    public List<ApprovalLog> logs(Long bookingId) {
        List<ApprovalLog> logs = approvalLogMapper.selectList(new LambdaQueryWrapper<ApprovalLog>()
                .eq(ApprovalLog::getBookingId, bookingId)
                .orderByAsc(ApprovalLog::getCreateTime));
        // 补上操作人姓名，方便前端直接展示时间轴
        for (ApprovalLog item : logs) {
            if (item.getOperatorId() != null) {
                User operator = userMapper.selectById(item.getOperatorId());
                item.setOperatorName(operator == null ? "系统" : operator.getRealName());
            }
        }
        return logs;
    }

    @Override
    public List<OccupiedSlot> occupied(Long deviceId) {
        if (deviceId == null) {
            throw new BusinessException("缺少设备 id");
        }
        List<OccupiedSlot> slots = bookingMapper.selectOccupied(deviceId, LocalDateTime.now());
        slots.forEach(s -> s.setStatusText(BookingStatus.desc(s.getStatus())));
        return slots;
    }

    private void writeLog(Long bookingId, Long operatorId, String action, String remark) {        ApprovalLog log = new ApprovalLog();
        log.setBookingId(bookingId);
        log.setOperatorId(operatorId);
        log.setAction(action);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        approvalLogMapper.insert(log);
    }

    private void requireAdmin() {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "只有管理员可以执行该操作");
        }
    }
}
