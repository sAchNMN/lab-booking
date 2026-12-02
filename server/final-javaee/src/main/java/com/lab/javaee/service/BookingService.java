package com.lab.javaee.service;

import com.lab.common.api.BookingQuery;
import com.lab.common.api.PageResult;
import com.lab.common.dto.AuditDTO;
import com.lab.common.dto.BookingCreateDTO;
import com.lab.common.entity.ApprovalLog;
import com.lab.common.entity.Booking;
import com.lab.common.vo.OccupiedSlot;

import java.util.List;

public interface BookingService {

    /** 提交预约（含时段冲突检测） */
    void create(BookingCreateDTO dto);

    /** 分页查询：学生只看自己，管理员看全部 */
    PageResult<Booking> page(BookingQuery query);

    Booking detail(Long id);

    /** 审批：通过 / 驳回 */
    void audit(AuditDTO dto);

    /** 用户取消预约 */
    void cancel(Long id);

    /** 管理员确认归还 */
    void finish(Long id);

    /** 审批流水 */
    List<ApprovalLog> logs(Long bookingId);

    /** 某设备已被占用的时段（供预约前提示，避免用户反复试错） */
    List<OccupiedSlot> occupied(Long deviceId);
}
