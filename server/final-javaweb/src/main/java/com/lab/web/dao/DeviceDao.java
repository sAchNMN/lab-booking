package com.lab.web.dao;

import com.lab.common.entity.Device;
import com.lab.web.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 设备 DAO。
 */
public class DeviceDao {

    private static final String BASE_SQL =
            "SELECT d.id, d.code, d.name, d.category_id, d.location, d.status, "
                    + "d.description, d.image, d.create_time, d.update_time, c.name AS category_name "
                    + "FROM device d LEFT JOIN category c ON c.id = d.category_id ";

    public List<Device> findAll(String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SQL);
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        if (hasKeyword) {
            sql.append("WHERE d.name LIKE ? OR d.code LIKE ? OR d.location LIKE ? ");
        }
        sql.append("ORDER BY d.id ASC");

        List<Device> list = new ArrayList<>();
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询设备列表失败", e);
        }
        return list;
    }

    public Device findById(Long id) {
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SQL + "WHERE d.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询设备失败", e);
        }
    }

    private Device map(ResultSet rs) throws SQLException {
        Device d = new Device();
        d.setId(rs.getLong("id"));
        d.setCode(rs.getString("code"));
        d.setName(rs.getString("name"));
        d.setCategoryId(rs.getLong("category_id"));
        d.setLocation(rs.getString("location"));
        d.setStatus(rs.getInt("status"));
        d.setDescription(rs.getString("description"));
        d.setImage(rs.getString("image"));
        d.setCategoryName(rs.getString("category_name"));
        if (rs.getTimestamp("create_time") != null) {
            d.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        if (rs.getTimestamp("update_time") != null) {
            d.setUpdateTime(rs.getTimestamp("update_time").toLocalDateTime());
        }
        return d;
    }
}
