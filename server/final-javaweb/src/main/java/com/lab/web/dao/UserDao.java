package com.lab.web.dao;

import com.lab.common.entity.User;
import com.lab.web.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 用户 DAO。
 * <p>
 * 全部使用 PreparedStatement 预编译，杜绝 SQL 注入 —— 答辩必问点。
 */
public class UserDao {

    public User findByUsername(String username) {
        String sql = "SELECT id, username, password, real_name, role, phone, student_no, status, create_time "
                + "FROM sys_user WHERE username = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败", e);
        }
    }

    public User findById(Long id) {
        String sql = "SELECT id, username, password, real_name, role, phone, student_no, status, create_time "
                + "FROM sys_user WHERE id = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败", e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRealName(rs.getString("real_name"));
        user.setRole(rs.getInt("role"));
        user.setPhone(rs.getString("phone"));
        user.setStudentNo(rs.getString("student_no"));
        user.setStatus(rs.getInt("status"));
        if (rs.getTimestamp("create_time") != null) {
            user.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        return user;
    }
}
