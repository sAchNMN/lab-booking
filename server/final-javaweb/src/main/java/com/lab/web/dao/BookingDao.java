package com.lab.web.dao;

import com.lab.common.constant.BookingStatus;
import com.lab.common.entity.Booking;
import com.lab.web.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 预约 DAO。
 * <p>
 * 注意 insert 里用了 Statement.RETURN_GENERATED_KEYS，
 * 目的是拿到自增主键，用于后续写审批流水表 —— 这是 JDBC 的一个经典考点。
 */
public class BookingDao {

    private static final String BASE_SQL =
            "SELECT b.id, b.device_id, b.user_id, b.start_time, b.end_time, b.purpose, "
                    + "b.status, b.version, b.audit_remark, b.create_time, b.update_time, "
                    + "d.name AS device_name, d.code AS device_code, d.location AS device_location, "
                    + "u.real_name AS user_name "
                    + "FROM booking b "
                    + "LEFT JOIN device d ON d.id = b.device_id "
                    + "LEFT JOIN sys_user u ON u.id = b.user_id ";

    /** 返回自增主键 */
    public Long insert(Booking booking) {
        String sql = "INSERT INTO booking(device_id, user_id, start_time, end_time, purpose, status, version, create_time, update_time) "
                + "VALUES(?, ?, ?, ?, ?, ?, 0, ?, ?)";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, booking.getDeviceId());
            ps.setLong(2, booking.getUserId());
            ps.setTimestamp(3, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(4, Timestamp.valueOf(booking.getEndTime()));
            ps.setString(5, booking.getPurpose());
            ps.setInt(6, booking.getStatus());
            ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("保存预约失败", e);
        }
    }

    public void insertLog(Long bookingId, Long operatorId, String action, String remark) {
        String sql = "INSERT INTO approval_log(booking_id, operator_id, action, remark, create_time) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bookingId);
            ps.setLong(2, operatorId);
            ps.setString(3, action);
            ps.setString(4, remark);
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存审批流水失败", e);
        }
    }

    /**
     * 冲突检测：同设备、状态为待审批或已通过、且时间段重叠。
     */
    public int countOverlap(Long deviceId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT COUNT(1) FROM booking "
                + "WHERE device_id = ? AND status IN (0, 1) AND start_time < ? AND end_time > ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, deviceId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("检测时段冲突失败", e);
        }
    }

    public List<Booking> findByUserId(Long userId) {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SQL + "WHERE b.user_id = ? ORDER BY b.create_time DESC")) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询预约列表失败", e);
        }
        return list;
    }

    public List<Booking> findAll() {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SQL + "ORDER BY b.create_time DESC")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询预约列表失败", e);
        }
        return list;
    }

    private Booking map(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getLong("id"));
        b.setDeviceId(rs.getLong("device_id"));
        b.setUserId(rs.getLong("user_id"));
        b.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        b.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        b.setPurpose(rs.getString("purpose"));
        b.setStatus(rs.getInt("status"));
        b.setVersion(rs.getInt("version"));
        b.setAuditRemark(rs.getString("audit_remark"));
        b.setDeviceName(rs.getString("device_name"));
        b.setDeviceCode(rs.getString("device_code"));
        b.setDeviceLocation(rs.getString("device_location"));
        b.setUserName(rs.getString("user_name"));
        b.setStatusText(BookingStatus.desc(b.getStatus()));
        if (rs.getTimestamp("create_time") != null) {
            b.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        return b;
    }
}
