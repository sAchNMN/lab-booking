package com.lab.web.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC 工具类。
 * <p>
 * 这里刻意使用「原始 JDBC + 手写 DAO」，因为 JavaWeb 课程的核心考点就是
 * 连接获取、PreparedStatement 预编译、ResultSet 映射、资源释放。
 * Spring Boot 版用 MyBatis-Plus 做了同样的事，答辩时可以对比讲「ORM 框架解决了什么」。
 * <p>
 * 注意：教学演示用 DriverManager 每次新建连接，真实项目应换成连接池（如 Druid / HikariCP）。
 */
public final class JdbcUtil {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = JdbcUtil.class.getClassLoader().getResourceAsStream("jdbc.properties")) {
            if (in == null) {
                throw new IllegalStateException("未找到 jdbc.properties");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("jdbc.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private JdbcUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("jdbc.url"),
                PROPS.getProperty("jdbc.username"),
                PROPS.getProperty("jdbc.password"));
    }

    public static void close(ResultSet rs, PreparedStatement ps, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ignored) {
            }
        }
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException ignored) {
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
