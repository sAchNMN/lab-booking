package com.lab.web.servlet;

import com.lab.common.constant.BookingStatus;
import com.lab.common.constant.DeviceStatus;
import com.lab.common.entity.Booking;
import com.lab.common.entity.Device;
import com.lab.common.entity.User;
import com.lab.web.dao.BookingDao;
import com.lab.web.dao.DeviceDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * 预约提交 Servlet：GET 展示表单，POST 处理提交。
 * <p>
 * 核心业务与 Spring Boot 版一致：设备状态校验 → 时段冲突检测 → 落库 → 写流水。
 * 区别在于这里需要手写 JDBC 并自己管理事务（本例只涉及两条 insert，
 * 严格来说应在同一 Connection 上 setAutoCommit(false)，见 README 的"可改进点"）。
 */
@WebServlet(name = "bookingCreateServlet", urlPatterns = "/booking/create")
public class BookingCreateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DeviceDao deviceDao = new DeviceDao();
    private final BookingDao bookingDao = new BookingDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idParam = req.getParameter("deviceId");
        if (idParam == null) {
            resp.sendRedirect(req.getContextPath() + "/device/list");
            return;
        }
        Device device = deviceDao.findById(Long.valueOf(idParam));
        if (device == null) {
            resp.sendRedirect(req.getContextPath() + "/device/list");
            return;
        }
        req.setAttribute("device", device);
        req.getRequestDispatcher("/WEB-INF/views/booking-form.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User loginUser = (User) session.getAttribute("loginUser");

        String deviceIdParam = req.getParameter("deviceId");
        String startParam = req.getParameter("startTime");
        String endParam = req.getParameter("endTime");
        String purpose = req.getParameter("purpose");

        Device device = null;
        String error = null;
        LocalDateTime start = null;
        LocalDateTime end = null;

        try {
            device = deviceDao.findById(Long.valueOf(deviceIdParam));
            if (device == null) {
                error = "设备不存在";
            } else if (device.getStatus() == null || device.getStatus() != DeviceStatus.AVAILABLE) {
                error = "该设备当前状态为「" + DeviceStatus.desc(device.getStatus()) + "」，暂不可预约";
            } else {
                // datetime-local 提交的格式为 2026-12-02T10:00
                start = LocalDateTime.parse(startParam);
                end = LocalDateTime.parse(endParam);
                if (!start.isBefore(end)) {
                    error = "结束时间必须晚于开始时间";
                } else if (start.isBefore(LocalDateTime.now())) {
                    error = "不能预约已经过去的时间段";
                } else if (bookingDao.countOverlap(device.getId(), start, end) > 0) {
                    error = "该时段已被预约，请更换时间";
                }
            }
        } catch (NumberFormatException | DateTimeParseException | NullPointerException e) {
            error = "请完整填写预约信息";
        }

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("device", device);
            req.getRequestDispatcher("/WEB-INF/views/booking-form.jsp").forward(req, resp);
            return;
        }

        Booking booking = new Booking();
        booking.setDeviceId(device.getId());
        booking.setUserId(loginUser.getId());
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setPurpose(purpose);
        booking.setStatus(BookingStatus.PENDING);

        Long bookingId = bookingDao.insert(booking);
        if (bookingId != null) {
            bookingDao.insertLog(bookingId, loginUser.getId(), "SUBMIT", "提交预约申请：" + device.getName());
        }

        session.setAttribute("flash", "预约申请已提交，等待管理员审批");
        resp.sendRedirect(req.getContextPath() + "/booking/list");
    }
}
